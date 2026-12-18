package com.mahmoud.dir3.data

import com.mahmoud.dir3.engine.PasswordAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * بيتأكد إن الباسورد مااتسربش باستخدام خدمة Have I Been Pwned بطريقة k-Anonymity:
 * بنبعت أول 5 حروف بس من بصمة SHA-1، والمقارنة بتتم على الموبايل. الباسورد نفسه عمره ما بيطلع.
 */
object BreachChecker {
    /** بيرجع عدد مرات ظهور الباسورد في تسريبات، أو null لو مفيش نت */
    suspend fun timesPwned(password: String): Int? = withContext(Dispatchers.IO) {
        val hash = PasswordAnalyzer.sha1Hex(password)
        val prefix = hash.take(5)
        val suffix = hash.drop(5)
        runCatching {
            val conn = URL("https://api.pwnedpasswords.com/range/$prefix").openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("Add-Padding", "true")
            conn.setRequestProperty("User-Agent", "Dir3-Android")
            try {
                conn.inputStream.bufferedReader().useLines { lines ->
                    lines.map { it.trim().split(':') }
                        .firstOrNull { it.size == 2 && it[0].equals(suffix, ignoreCase = true) }
                        ?.get(1)?.toIntOrNull() ?: 0
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}
