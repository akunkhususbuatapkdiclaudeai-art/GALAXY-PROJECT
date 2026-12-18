package com.galaxy.project

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Mencatat setiap aktivitas pengguna (fitur apa yang dibuka, kapan) secara lokal.
 * Dipakai oleh QuickMenuAdapter dan bottom nav agar Riwayat benar-benar berisi data nyata.
 */
object HistoryManager {

    private const val PREFS_NAME = "galaxy_history_prefs"
    private const val KEY_HISTORY = "history_json_array"
    private const val MAX_ENTRIES = 100

    fun logActivity(context: Context, title: String) {
        val list = getAll(context)
        list.add(0, HistoryItem(title = title, timestamp = System.currentTimeMillis()))
        val trimmed = if (list.size > MAX_ENTRIES) list.subList(0, MAX_ENTRIES) else list
        saveAll(context, trimmed)
    }

    fun getAll(context: Context): MutableList<HistoryItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_HISTORY, null) ?: return mutableListOf()
        val result = mutableListOf<HistoryItem>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    HistoryItem(
                        title = obj.getString("title"),
                        timestamp = obj.getLong("timestamp")
                    )
                )
            }
        } catch (e: Exception) {
            return mutableListOf()
        }
        return result
    }

    fun clearAll(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    private fun saveAll(context: Context, list: List<HistoryItem>) {
        val array = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("title", item.title)
            obj.put("timestamp", item.timestamp)
            array.put(obj)
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }
}
