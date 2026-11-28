package dev.xp.android

/**
 * Hitungan kerja renderer untuk benchmark dan debugging: berapa kali komponen dirender runtime
 * typed, dan berapa kali node dirender ulang Compose (yang dilewati tidak dihitung).
 */
object XPStats {
    @JvmField var componentRenders: Long = 0
    @JvmField var nodeCompositions: Long = 0

    fun reset() {
        componentRenders = 0
        nodeCompositions = 0
    }
}
