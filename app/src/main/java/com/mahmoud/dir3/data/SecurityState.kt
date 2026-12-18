package com.mahmoud.dir3.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** حالة أمان الجهاز مشتركة بين الشاشات عشان منفحصش كل مرة */
object SecurityState {
    private val _audit = MutableStateFlow<AuditSummary?>(null)
    val audit: StateFlow<AuditSummary?> = _audit

    private val _checks = MutableStateFlow<List<DeviceCheck>>(emptyList())
    val checks: StateFlow<List<DeviceCheck>> = _checks

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    suspend fun refresh(context: Context) {
        if (_loading.value) return
        _loading.value = true
        try {
            val a = AppAuditor.audit(context.applicationContext)
            _audit.value = a
            _checks.value = DeviceChecker.run(context.applicationContext, a)
        } finally {
            _loading.value = false
        }
    }

    suspend fun ensureLoaded(context: Context) {
        if (_audit.value == null) refresh(context)
    }
}
