package com.nadinee.christmastree.domain.generator

class DeterministicRng(seed: Int) {
    private var state: Int = seed

    fun nextFloat(): Float {
        state += 0x6D2B79F5
        var t = state
        t = (t xor (t ushr 15)) * (t or 1)
        t = t xor (t + (t xor (t ushr 7)) * (t or 61))
        val unsigned = (t xor (t ushr 14)).toLong() and 0xFFFFFFFFL
        return unsigned.toFloat() / 4294967296.0f
    }

    fun nextInt(bound: Int): Int {
        if (bound <= 0) return 0
        return (nextFloat() * bound).toInt().coerceIn(0, bound - 1)
    }

    fun nextRange(min: Float, max: Float): Float = min + nextFloat() * (max - min)
}
