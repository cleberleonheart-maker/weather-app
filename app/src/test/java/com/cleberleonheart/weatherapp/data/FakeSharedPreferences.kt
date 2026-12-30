package com.cleberleonheart.weatherapp.data

import android.content.SharedPreferences

/**
 * Minimal in-memory [SharedPreferences] for JVM unit tests. Writes go straight to the backing
 * map (the repository always calls [Editor.apply] after editing), which is enough to exercise the
 * real cache serialization/decision logic without Android runtime or mocking libraries.
 */
class FakeSharedPreferences : SharedPreferences {

    private val map = mutableMapOf<String, Any?>()

    override fun getAll(): Map<String, *> = map.toMap()

    override fun getString(key: String, defValue: String?): String? =
        map[key] as String? ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? =
        map[key] as Set<String>? ?: defValues

    override fun getInt(key: String, defValue: Int): Int = (map[key] as? Int) ?: defValue

    override fun getLong(key: String, defValue: Long): Long = (map[key] as? Long) ?: defValue

    override fun getFloat(key: String, defValue: Float): Float = (map[key] as? Float) ?: defValue

    override fun getBoolean(key: String, defValue: Boolean): Boolean =
        (map[key] as? Boolean) ?: defValue

    override fun contains(key: String): Boolean = map.containsKey(key)

    override fun edit(): SharedPreferences.Editor = Editor()

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?
    ) {
    }

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?
    ) {
    }

    private inner class Editor : SharedPreferences.Editor {

        override fun clear(): SharedPreferences.Editor {
            map.clear()
            return this
        }

        override fun remove(key: String): SharedPreferences.Editor {
            map.remove(key)
            return this
        }

        override fun putString(key: String, value: String?): SharedPreferences.Editor {
            map[key] = value
            return this
        }

        override fun putStringSet(key: String, values: Set<String>?): SharedPreferences.Editor {
            map[key] = values
            return this
        }

        override fun putInt(key: String, value: Int): SharedPreferences.Editor {
            map[key] = value
            return this
        }

        override fun putLong(key: String, value: Long): SharedPreferences.Editor {
            map[key] = value
            return this
        }

        override fun putFloat(key: String, value: Float): SharedPreferences.Editor {
            map[key] = value
            return this
        }

        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor {
            map[key] = value
            return this
        }

        override fun apply() {}

        override fun commit(): Boolean = true
    }
}