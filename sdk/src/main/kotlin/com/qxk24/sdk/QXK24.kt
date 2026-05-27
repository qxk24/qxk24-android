/**
 * ============================================================
 * QXK24 SDK
 * ============================================================
 * Module      : Public API
 * Platform    : Android (Kotlin)
 * QXK24       : Kernel v1.7.0
 * Founder     : Masa Bayu
 * Created     : 2026-05-27
 * ============================================================
 */

package com.qxk24.sdk

object QXK24 {
    val kernelVersion: String get() = QXK24Config.KERNEL_VERSION
    val client: QXK24Client = QXK24Client()

    fun configure(configuration: QXK24Configuration) {
        QXK24Config.configure(configuration)
    }
}
