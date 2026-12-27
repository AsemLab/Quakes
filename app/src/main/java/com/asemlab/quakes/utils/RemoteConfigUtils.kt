package com.asemlab.quakes.utils

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigInfo
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

object RemoteConfigUtils {

    private const val TAG = "RemoteConfigUtils"
    private const val RELEASE_FETCH_INTERVAL_SECONDS = 60 * 60L

    private val remoteConfig by lazy { FirebaseRemoteConfig.getInstance() }
    private lateinit var configurationTask: Task<FirebaseRemoteConfigInfo>

    /** Applies local defaults before fetching and activating values in the background. */
    fun initialize(
        defaults: Map<String, Any> = emptyMap(),
        isDebug: Boolean = false,
    ): Task<Boolean> {
        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(
                if (isDebug) 0L else RELEASE_FETCH_INTERVAL_SECONDS
            )
            .build()

        configurationTask = remoteConfig.setConfigSettingsAsync(settings)
            .onSuccessTask { remoteConfig.ensureInitialized() }

        return configurationTask
            .onSuccessTask { remoteConfig.setDefaultsAsync(defaults) }
            .addOnFailureListener { exception ->
                Log.w(TAG, "Remote Config initialization failed.", exception)
            }
            .onSuccessTask { fetchAndActivate() }
    }

    /** Call after initialize(); returns true only when newly fetched values were activated. */
    fun fetchAndActivate(): Task<Boolean> {
        return configurationTask
            .onSuccessTask { remoteConfig.fetchAndActivate() }
            .addOnSuccessListener { updated ->
                Log.d(TAG, "Remote Config fetch completed. Values updated: $updated")
            }
            .addOnFailureListener { exception ->
                // The SDK retains activated values and local defaults when fetching fails.
                Log.w(TAG, "Remote Config fetch failed; keeping current values.", exception)
            }
    }

    fun getString(key: String): String = remoteConfig.getString(key)

    fun getBoolean(key: String): Boolean = remoteConfig.getBoolean(key)

    fun getLong(key: String): Long = remoteConfig.getLong(key)

    fun getDouble(key: String): Double = remoteConfig.getDouble(key)
}
