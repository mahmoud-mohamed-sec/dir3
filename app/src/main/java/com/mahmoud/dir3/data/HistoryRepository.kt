package com.mahmoud.dir3.data

import android.content.Context
import com.mahmoud.dir3.engine.RiskLevel
import com.mahmoud.dir3.engine.ScanResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

data class HistoryItem(
    val time: Long,
    val preview: String,
    val level: RiskLevel,
    val score: Int,
    val fullText: String,
)

/** سجل الفحوصات بيتخزن على الموبايل بس (آخر 100 فحص) */
class HistoryRepository(context: Context) {
    private val prefs = context.getSharedPreferences("dir3", Context.MODE_PRIVATE)
    private val _items = MutableStateFlow(load())
    val items: StateFlow<List<HistoryItem>> = _items

    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(v) = prefs.edit().putBoolean("onboarded", v).apply()

    val totalScans: Int get() = prefs.getInt("total", 0)
    val threatsFound: Int get() = prefs.getInt("threats", 0)

    fun add(result: ScanResult) {
        val item = HistoryItem(
            time = System.currentTimeMillis(),
            preview = result.input.replace('\n', ' ').take(120),
            level = result.level,
            score = result.score,
            fullText = result.input.take(4000),
        )
        val list = (listOf(item) + _items.value).take(100)
        _items.value = list
        prefs.edit()
            .putString("history", serialize(list))
            .putInt("total", totalScans + 1)
            .putInt("threats", threatsFound + if (result.level.ordinal >= RiskLevel.HIGH.ordinal) 1 else 0)
            .apply()
    }

    fun clear() {
        _items.value = emptyList()
        prefs.edit().remove("history").apply()
    }

    private fun serialize(list: List<HistoryItem>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().put("t", it.time).put("p", it.preview).put("l", it.level.name).put("s", it.score).put("f", it.fullText))
        }
    }.toString()

    private fun load(): List<HistoryItem> = runCatching {
        val arr = JSONArray(prefs.getString("history", "[]"))
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            HistoryItem(o.getLong("t"), o.getString("p"), RiskLevel.valueOf(o.getString("l")), o.getInt("s"), o.optString("f", o.getString("p")))
        }
    }.getOrDefault(emptyList())
}
