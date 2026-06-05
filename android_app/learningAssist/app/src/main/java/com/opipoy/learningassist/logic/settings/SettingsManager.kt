package com.opipoy.learningassist.logic.settings
import android.content.Context
import android.util.Log
import java.security.MessageDigest
import androidx.datastore.preferences.preferencesDataStore
import com.russhwolf.settings.coroutines.FlowSettings
import com.russhwolf.settings.datastore.DataStoreSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "settings")
class SettingsManager(context: Context) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    // 2. Wrap it using Russhwolf's settings
    private val settings: FlowSettings = DataStoreSettings(context.dataStore)

    // --- NON-SUSPENDED WRITE FUNCTIONS (Safe for UI clicks) ---
    fun putString(key: String, value: String) {
        scope.launch { settings.putString(key, value) }
    }

    fun putInt(key: String, value: Int) {
        scope.launch { settings.putInt(key, value)}
    }

    fun putBoolean(key: String, value: Boolean) {
        scope.launch { settings.putBoolean(key, value) }
    }

    // --- READ FUNCTIONS (Exposes data streams to the UI) ---
    fun getStringFlow(key: String, default: String): Flow<String> = settings.getStringFlow(key, default)
    fun getIntFlow(key: String, default: Int): Flow<Int> = settings.getIntFlow(key, default)
    fun getBooleanFlow(key: String, default: Boolean): Flow<Boolean> = settings.getBooleanFlow(key, default)

    suspend fun getString(key: String, default: String): String = settings.getString(key, default)
    suspend fun getInt(key: String, default: Int): Int = settings.getInt(key, default)
    suspend fun getBoolean(key: String, default: Boolean): Boolean = settings.getBoolean(key, default)
}

abstract class Setting<T> (val name: String,val default: T, val manager: SettingsManager) {
    abstract fun getFlow() : Flow<T>
    abstract fun set(value: T)
}
class BoolSetting(name: String,default: Boolean, manager: SettingsManager): Setting<Boolean>(name, default, manager) {
    override fun set(value: Boolean) {
        manager.putBoolean(name, value)
    }

    override fun getFlow(): Flow<Boolean> {
        return manager.getBooleanFlow(name, default)
    }
}
class StrSetting(name: String,default: String, manager: SettingsManager): Setting<String>(name, default, manager) {
    override fun set(value: String) {
        manager.putString(name, value)
    }

    override fun getFlow(): Flow<String> {
        return manager.getStringFlow(name, default)
    }
}
class PassSetting(name: String,default: String, manager: SettingsManager): Setting<String>(name, default, manager){
    override fun set(value: String) {
        val hash = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
        manager.putString(name, hash)
    }
    override fun getFlow(): Flow<String> {
        return manager.getStringFlow("", default)
    }
}
