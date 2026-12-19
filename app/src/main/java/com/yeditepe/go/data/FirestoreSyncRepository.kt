package com.yeditepe.go.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.Language
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FirestoreSyncRepository(
    private val plantsRepository: PlantsRepository,
    private val settingsRepository: SettingsRepository,
    firestore: FirebaseFirestore,
) : SyncRepository {
    private val users = firestore.collection("users")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null

    override fun start(userId: String) {
        job?.cancel()
        job = scope.launch {
            val doc = users.document(userId)
            val saved = loadOrWait(userId)
            if (saved.exists()) copyToPhone(saved)

            combine(
                plantsRepository.getDiscoveredIdsStream(),
                settingsRepository.getSettingsStream(),
            ) { ids, settings ->
                mapOf(
                    "discovered" to FieldValue.arrayUnion(*ids.toTypedArray()),
                    "name" to settings.name,
                    "avatar" to settings.avatar.name,
                    "vibration" to settings.vibration,
                    "language" to settings.language.name,
                )
            }.collect { doc.set(it, SetOptions.merge()) }
        }
    }

    override fun stopAndClear() {
        job?.cancel()
        job = null
        scope.launch {
            plantsRepository.deleteAllDiscoveredPlants()
            settingsRepository.resetUserSettings()
        }
    }

    private suspend fun loadOrWait(userId: String): DocumentSnapshot {
        while (true) {
            try {
                return users.document(userId).get().await()
            } catch (e: Exception) {
                delay(5_000)
            }
        }
    }

    private suspend fun copyToPhone(saved: DocumentSnapshot) {
        val ids = (saved.get("discovered") as? List<*>).orEmpty().mapNotNull { (it as? Number)?.toInt() }
        plantsRepository.addDiscoveredPlants(ids.toSet())
        val settings = settingsRepository.getSettingsStream().first()
        settingsRepository.updateProfile(
            name = saved.getString("name") ?: settings.name,
            avatar = Avatar.entries.firstOrNull { it.name == saved.getString("avatar") } ?: settings.avatar,
        )
        saved.getBoolean("vibration")
            ?.let { settingsRepository.updateVibration(it) }
        Language.entries.firstOrNull { it.name == saved.getString("language") }
            ?.let { settingsRepository.updateLanguage(it) }
    }
}
