package com.yeditepe.go.fake

import com.yeditepe.go.data.Haptics

class FakeHaptics : Haptics {
    var buzzCount = 0
        private set

    override fun buzz() {
        buzzCount++
    }
}
