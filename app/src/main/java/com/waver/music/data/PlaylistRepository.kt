package com.waver.music.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class UserPlaylist(
    val id: String,
    val name: String,
    val trackIds: List<Long>
)

class PlaylistRepository(context: Context) {

    private val prefs = context.getSharedPreferences("waver_playlists", Context.MODE_PRIVATE)

    fun loadPlaylists(): List<UserPlaylist> {
        val raw = prefs.getString(KEY_PLAYLISTS, null) ?: return defaultPlaylists()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val idsArr = obj.getJSONArray("trackIds")
                val ids = List(idsArr.length()) { j -> idsArr.getLong(j) }
                UserPlaylist(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    trackIds = ids
                )
            }
        }.getOrElse { defaultPlaylists() }
    }

    fun savePlaylists(playlists: List<UserPlaylist>) {
        val arr = JSONArray()
        playlists.forEach { pl ->
            val obj = JSONObject().apply {
                put("id", pl.id)
                put("name", pl.name)
                put("trackIds", JSONArray(pl.trackIds))
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_PLAYLISTS, arr.toString()).apply()
    }

    private fun defaultPlaylists() = listOf(
        UserPlaylist(id = "favorites", name = "Favorites", trackIds = emptyList())
    )

    companion object {
        private const val KEY_PLAYLISTS = "playlists_json"
    }
}