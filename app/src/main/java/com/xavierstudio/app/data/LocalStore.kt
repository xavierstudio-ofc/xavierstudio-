package com.xavierstudio.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Semua data aplikasi disimpan di penyimpanan internal privat (filesDir / shared_prefs).
 * Android menghapus folder ini otomatis saat aplikasi di-uninstall; backup cloud dimatikan di manifest.
 */
object LocalStore {
    private const val PREFS = "xs_store"

    data class Note(val id: Long, val title: String, val body: String, val updated: Long)

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun recent(c: Context, key: String): List<String> {
        val a = try { JSONArray(prefs(c).getString(key, "[]")) } catch (e: Exception) { JSONArray() }
        return List(a.length()) { a.getString(it) }
    }

    fun pushRecent(c: Context, key: String, value: String, max: Int = 8) {
        val l = (listOf(value) + recent(c, key).filter { it != value }).take(max)
        prefs(c).edit().putString(key, JSONArray(l).toString()).apply()
    }

    fun clearRecent(c: Context, key: String) = prefs(c).edit().remove(key).apply()

    private fun notesFile(c: Context) = File(c.filesDir, "notes.json")

    fun notes(c: Context): List<Note> {
        val f = notesFile(c)
        if (!f.exists()) return emptyList()
        return try {
            val a = JSONArray(f.readText())
            List(a.length()) {
                val o = a.getJSONObject(it)
                Note(o.getLong("id"), o.optString("title"), o.optString("body"), o.optLong("updated"))
            }.sortedByDescending { it.updated }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveNotes(c: Context, list: List<Note>) {
        val a = JSONArray()
        list.forEach {
            a.put(JSONObject().put("id", it.id).put("title", it.title).put("body", it.body).put("updated", it.updated))
        }
        val tmp = File(c.filesDir, "notes.json.tmp")
        tmp.writeText(a.toString())
        if (!tmp.renameTo(notesFile(c))) {
            notesFile(c).writeText(a.toString())
            tmp.delete()
        }
    }

    private fun size(f: File?): Long =
        if (f == null || !f.exists()) 0L else if (f.isFile) f.length() else (f.listFiles()?.sumOf { size(it) } ?: 0L)

    fun usageBytes(c: Context): Long =
        size(c.filesDir) + size(c.cacheDir) + size(File(c.filesDir.parentFile, "shared_prefs"))

    fun clearAll(c: Context) {
        prefs(c).edit().clear().apply()
        c.filesDir.listFiles()?.forEach { it.deleteRecursively() }
        c.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
    }
}
