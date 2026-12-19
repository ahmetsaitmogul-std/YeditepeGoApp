package com.yeditepe.go.data

interface SyncRepository {
    fun start(userId: String)

    fun stopAndClear()
}
