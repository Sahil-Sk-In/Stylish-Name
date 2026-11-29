package com.sahil.namemaker.utils

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object UpdateChecker {

    private const val KEY_LATEST_VERSION_CODE = "latest_version_code"
    private const val KEY_LATEST_VERSION_NAME = "latest_version_name"
    private const val KEY_UPDATE_TITLE = "update_title"
    private const val KEY_UPDATE_MESSAGE = "update_message"
    private const val KEY_UPDATE_URL = "update_url"
    private const val KEY_IS_FORCE_UPDATE = "is_force_update"

    private const val DEFAULT_TELEGRAM_URL = "https://t.me/sahil_stylish"

    fun checkForUpdates(activity: Activity, manualCheck: Boolean = false) {
        if (activity.isFinishing || activity.isDestroyed) return

        val appCtx = activity.applicationContext
        val pInfo = try {
            activity.packageManager.getPackageInfo(activity.packageName, 0)
        } catch (_: Exception) {
            null
        }
        val currentVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pInfo?.longVersionCode ?: 8L
        } else {
            @Suppress("DEPRECATION")
            pInfo?.versionCode?.toLong() ?: 8L
        }
        val currentVersionName = pInfo?.versionName ?: "3.5.0"

        // Initialize Firebase & Remote Config off the main thread so startup never stutters
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FirebaseApp.initializeApp(appCtx)
            } catch (_: Exception) {
            }

            val remoteConfig = try {
                FirebaseRemoteConfig.getInstance()
            } catch (e: Exception) {
                if (manualCheck) {
                    withContext(Dispatchers.Main) {
                        if (!activity.isFinishing && !activity.isDestroyed) {
                            Toast.makeText(activity, "Unable to check updates right now", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                return@launch
            }

            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(if (manualCheck) 0L else 300L)
                .build()
            remoteConfig.setConfigSettingsAsync(configSettings)

            val defaults: Map<String, Any> = mapOf(
                KEY_LATEST_VERSION_CODE to currentVersionCode,
                KEY_LATEST_VERSION_NAME to currentVersionName,
                KEY_UPDATE_TITLE to "New Update Available! 🚀",
                KEY_UPDATE_MESSAGE to "A new version of Name Maker is available on our Telegram channel with new fonts, VIP styles, and enhancements!",
                KEY_UPDATE_URL to DEFAULT_TELEGRAM_URL,
                KEY_IS_FORCE_UPDATE to false
            )
            remoteConfig.setDefaultsAsync(defaults)

            withContext(Dispatchers.Main) {
                if (activity.isFinishing || activity.isDestroyed) return@withContext
                remoteConfig.fetchAndActivate().addOnCompleteListener(activity) {
                    if (activity.isFinishing || activity.isDestroyed) return@addOnCompleteListener

                    val latestVersionCode = remoteConfig.getLong(KEY_LATEST_VERSION_CODE)
                    if (latestVersionCode > currentVersionCode) {
                        val latestVersionName = remoteConfig.getString(KEY_LATEST_VERSION_NAME).ifEmpty { "3.5.0" }
                        val updateTitle = remoteConfig.getString(KEY_UPDATE_TITLE).ifEmpty { "New Update Available! 🚀" }
                        val updateMessage = remoteConfig.getString(KEY_UPDATE_MESSAGE)
                        val updateUrl = remoteConfig.getString(KEY_UPDATE_URL).ifEmpty { DEFAULT_TELEGRAM_URL }
                        val isForce = remoteConfig.getBoolean(KEY_IS_FORCE_UPDATE)

                        val dialogMessage = buildString {
                            append(updateMessage)
                            append("\n\n")
                            append("• Installed: v$currentVersionName (b$currentVersionCode)\n")
                            append("• New Version: v$latestVersionName (b$latestVersionCode)")
                        }

                        val builder = MaterialAlertDialogBuilder(activity)
                            .setTitle(updateTitle)
                            .setMessage(dialogMessage)
                            .setCancelable(!isForce)
                            .setPositiveButton("Update on Telegram ⚡") { _, _ ->
                                try {
                                    activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl)))
                                } catch (_: Exception) {
                                    Toast.makeText(activity, "Unable to open link: $updateUrl", Toast.LENGTH_SHORT).show()
                                }
                            }

                        if (isForce) {
                            builder.setNegativeButton("Exit App") { _, _ ->
                                activity.finishAffinity()
                            }
                        } else {
                            builder.setNegativeButton("Later", null)
                        }

                        try {
                            builder.show()
                        } catch (_: Exception) {
                        }
                    } else if (manualCheck) {
                        Toast.makeText(
                            activity,
                            "You're using the latest version (v$currentVersionName)!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }
}
