package it.prova.guinnesscagliari.data

import android.content.Context

/** Salva gli id dei locali preferiti sul telefono (SharedPreferences). */
class FavoritesStore(context: Context) {

    private val prefs = context.getSharedPreferences("preferiti", Context.MODE_PRIVATE)

    fun load(): Set<String> = prefs.getStringSet(KEY, emptySet())?.toSet() ?: emptySet()

    fun save(ids: Set<String>) {
        prefs.edit().putStringSet(KEY, ids).apply()
    }

    private companion object {
        const val KEY = "ids"
    }
}
