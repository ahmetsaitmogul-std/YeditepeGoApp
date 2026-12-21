package com.yeditepe.go.fake

import com.yeditepe.go.data.AuthRepository
import com.yeditepe.go.data.NotSchoolEmailException

class FakeAuthRepository(signedIn: Boolean = false) : AuthRepository {
    override var userId: String? = if (signedIn) FakeDataSource.userId else null
        private set
    override var email: String? = if (signedIn) FakeDataSource.email else null
        private set

    var resetEmail: String? = null
        private set

    override suspend fun signIn(email: String, password: String) {
        if (!email.endsWith("yeditepe.edu.tr")) throw NotSchoolEmailException()
        userId = FakeDataSource.userId
        this.email = email
    }

    override suspend fun signUp(email: String, password: String) {
        if (!email.endsWith("yeditepe.edu.tr")) throw NotSchoolEmailException()
    }

    override suspend fun resetPassword(email: String) {
        resetEmail = email
    }

    override fun signOut() {
        userId = null
        email = null
    }
}
