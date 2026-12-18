package com.galaxy.project

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Penyimpanan lokal untuk fitur Catatan, memakai SharedPreferences + JSON bawaan Android.
 * Tidak butuh dependency tambahan (Gson dll).
 */
object NotesStorage {

    private const val PREFS_NAME = "galaxy_notes_prefs"
    private const val KEY_NOTES = "notes_json_array"

    fun getAll(context: Context): MutableList<NoteItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_NOTES, null) ?: return mutableListOf()
        val result = mutableListOf<NoteItem>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    NoteItem(
                        id = obj.getLong("id"),
                        text = obj.getString("text"),
                        createdAt = obj.getLong("createdAt")
                    )
                )
            }
        } catch (e: Exception) {
            // Data korup, kembalikan list kosong agar app tidak crash
            return mutableListOf()
        }
        return result.sortedByDescending { it.createdAt }.toMutableList()
    }

    fun add(context: Context, text: String) {
        val notes = getAll(context)
        notes.add(0, NoteItem(id = System.currentTimeMillis(), text = text, createdAt = System.currentTimeMillis()))
        saveAll(context, notes)
    }

    fun delete(context: Context, id: Long) {
        val notes = getAll(context)
        notes.removeAll { it.id == id }
        saveAll(context, notes)
    }

    private fun saveAll(context: Context, notes: List<NoteItem>) {
        val array = JSONArray()
        for (note in notes) {
            val obj = JSONObject()
            obj.put("id", note.id)
            obj.put("text", note.text)
            obj.put("createdAt", note.createdAt)
            array.put(obj)
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_NOTES, array.toString()).apply()
    }
}
