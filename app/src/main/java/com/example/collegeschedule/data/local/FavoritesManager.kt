package com.example.collegeschedule.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.collegeschedule.data.dto.GroupDto

class FavoritesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun addFavorite(group: GroupDto) {
        val favorites = getFavorites().toMutableList()
        if (favorites.none { it.groupId == group.groupId }) {
            favorites.add(group)
            saveFavorites(favorites)
        }
    }

    fun removeFavorite(group: GroupDto) {
        val favorites = getFavorites().toMutableList()
        favorites.removeAll { it.groupId == group.groupId }
        saveFavorites(favorites)
    }

    fun isFavorite(groupId: Int): Boolean {
        return getFavorites().any { it.groupId == groupId }
    }

    fun getFavorites(): List<GroupDto> {
        val json = prefs.getString("favorites_list", "[]") ?: "[]"
        val type = object : TypeToken<List<GroupDto>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun saveFavorites(favorites: List<GroupDto>) {
        val json = gson.toJson(favorites)
        prefs.edit().putString("favorites_list", json).apply()
    }
}