package com.yeditepe.go.data

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(private val auth: FirebaseAuth) : AuthRepository {
    override val userId: String?
        get() = auth.currentUser?.takeIf { it.isEmailVerified }?.uid

    override val email: String?
        get() = auth.currentUser?.takeIf { it.isEmailVerified }?.email

    override suspend fun signIn(email: String, password: String) {
        val user = auth.signInWithEmailAndPassword(email, password).await().user ?: return
        user.reload().await()
        if (!user.isEmailVerified) {
            runCatching { user.sendEmailVerification().await() }
            auth.signOut()
            throw EmailNotVerifiedException()
        }
    }

    override suspend fun signUp(email: String, password: String) {
        if (!isSchoolEmail(email)) throw NotSchoolEmailException()
        val user = auth.createUserWithEmailAndPassword(email, password).await().user ?: return
        user.sendEmailVerification().await()
        auth.signOut()
    }

    override suspend fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    override fun signOut() = auth.signOut()

    private fun isSchoolEmail(email: String) = SCHOOL_EMAIL.matches(email.lowercase())

    private companion object {
        val SCHOOL_EMAIL = Regex("""[^@\s]+@([a-z0-9-]+\.)*yeditepe\.edu\.tr""")
    }
}
