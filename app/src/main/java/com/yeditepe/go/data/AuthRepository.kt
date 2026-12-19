package com.yeditepe.go.data

class NotSchoolEmailException : Exception()

class EmailNotVerifiedException : Exception()

interface AuthRepository {
    val userId: String?

    val email: String?

    suspend fun signIn(email: String, password: String)

    suspend fun signUp(email: String, password: String)

    suspend fun resetPassword(email: String)

    fun signOut()
}
