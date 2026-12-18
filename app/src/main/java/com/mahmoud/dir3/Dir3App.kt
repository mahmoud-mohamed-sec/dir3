package com.mahmoud.dir3

import android.app.Application
import com.mahmoud.dir3.data.HistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow

class Dir3App : Application() {
    lateinit var history: HistoryRepository
        private set

    /** نص جاي من "مشاركة" أو "تحديد نص" في تطبيق تاني ومستني يتفحص */
    val pendingScan = MutableStateFlow<String?>(null)

    override fun onCreate() {
        super.onCreate()
        history = HistoryRepository(this)
    }
}
