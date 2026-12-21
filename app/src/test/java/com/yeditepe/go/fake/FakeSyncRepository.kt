package com.yeditepe.go.fake

import com.yeditepe.go.data.SyncRepository

class FakeSyncRepository : SyncRepository {
    var syncedUserId: String? = null
        private set
    var cleared = false
        private set

    override fun start(userId: String) {
        syncedUserId = userId
    }

    override fun stopAndClear() {
        syncedUserId = null
        cleared = true
    }
}
