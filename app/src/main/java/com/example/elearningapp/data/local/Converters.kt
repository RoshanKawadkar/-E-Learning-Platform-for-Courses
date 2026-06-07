package com.example.elearningapp.data.local

import androidx.room.TypeConverter
import com.example.elearningapp.model.Module
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    companion object {
        private val gson = Gson()

        @TypeConverter
        @JvmStatic
        fun fromModuleList(list: List<Module>?): String {
            return gson.toJson(list)
        }

        @TypeConverter
        @JvmStatic
        fun toModuleList(value: String?): List<Module> {
            val listType = object : TypeToken<List<Module>>() {}.type
            return gson.fromJson(value, listType) ?: ArrayList()
        }

        @TypeConverter
        @JvmStatic
        fun fromStringSet(set: Set<String>?): String {
            return gson.toJson(set)
        }

        @TypeConverter
        @JvmStatic
        fun toStringSet(value: String?): Set<String> {
            val setType = object : TypeToken<HashSet<String>>() {}.type
            return gson.fromJson(value, setType) ?: HashSet()
        }

        @TypeConverter
        @JvmStatic
        fun fromStringMap(map: Map<String, Int>?): String {
            return gson.toJson(map)
        }

        @TypeConverter
        @JvmStatic
        fun toStringMap(value: String?): Map<String, Int> {
            val mapType = object : TypeToken<HashMap<String, Int>>() {}.type
            return gson.fromJson(value, mapType) ?: HashMap()
        }
    }
}
