package com.bellogatecaliphate.calltidy.domain.security

import android.content.Context
import android.os.SystemClock
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
open class SecurePreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context?
) {
    private val prefs by lazy {
        val ctx = checkNotNull(context) { "Context is null in SecurePreferencesManager" }
        try {
            val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

            EncryptedSharedPreferences.create(
                "calltidy_secure_prefs",
                masterKeyAlias,
                ctx,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            ctx.getSharedPreferences("calltidy_secure_prefs_fallback", Context.MODE_PRIVATE)
        }
    }

    fun getTrialStartTimestamp(): Long {
        return prefs.getLong(KEY_TRIAL_START, 0L)
    }

    open fun isTrialStarted(): Boolean {
        return prefs.getLong(KEY_TRIAL_START, 0L) > 0L
    }

    open fun ensureTrialStarted(): Long {
        var start = prefs.getLong(KEY_TRIAL_START, 0L)
        if (start == 0L) {
            start = System.currentTimeMillis()
            prefs.edit()
                .putLong(KEY_TRIAL_START, start)
                .putLong(KEY_TRIAL_START_UPTIME, SystemClock.elapsedRealtime())
                .apply()
        }
        return start
    }

    fun setTrialStartTimestamp(timestampMs: Long) {
        prefs.edit().putLong(KEY_TRIAL_START, timestampMs).apply()
    }

    fun isSubscribed(): Boolean {
        return prefs.getBoolean(KEY_IS_SUBSCRIBED, false)
    }

    fun setSubscribed(subscribed: Boolean, purchaseToken: String? = null) {
        prefs.edit()
            .putBoolean(KEY_IS_SUBSCRIBED, subscribed)
            .putString(KEY_PURCHASE_TOKEN, purchaseToken ?: "")
            .apply()
    }

    fun getCachedPrice(): String {
        return prefs.getString(KEY_CACHED_PRICE, "₦300") ?: "₦300"
    }

    fun setCachedPrice(price: String) {
        prefs.edit().putString(KEY_CACHED_PRICE, price).apply()
    }

    open fun isAutomaticCleanupEnabled(): Boolean {
        return prefs.getBoolean(KEY_AUTO_CLEANUP_ENABLED, false)
    }

    open fun setAutomaticCleanupEnabled(enabled: Boolean) {
        if (enabled) {
            ensureTrialStarted()
        }
        prefs.edit().putBoolean(KEY_AUTO_CLEANUP_ENABLED, enabled).apply()
    }

    open fun getCleanupIntervalMinutes(): Int {
        return prefs.getInt(KEY_CLEANUP_INTERVAL, 0)
    }

    open fun setCleanupIntervalMinutes(minutes: Int) {
        prefs.edit().putInt(KEY_CLEANUP_INTERVAL, minutes).apply()
    }

    fun getLastCleanupTimestampMs(): Long {
        return prefs.getLong(KEY_LAST_CLEANUP_TIME, 0L)
    }

    fun setLastCleanupTimestampMs(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_CLEANUP_TIME, timestamp).apply()
    }

    fun calculateTrialDaysRemaining(): Int {
        if (isSubscribed()) return 3

        val start = getTrialStartTimestamp()
        if (start == 0L) {
            return 3
        }

        val now = System.currentTimeMillis()
        if (now < start) {
            return 3
        }

        val elapsedMillis = now - start
        val elapsedDays = (elapsedMillis / (1000 * 60 * 60 * 24)).toInt()
        val daysRemaining = 3 - elapsedDays

        return daysRemaining.coerceAtLeast(0)
    }

    open fun isDailyNotificationEnabled(): Boolean {
        return prefs.getBoolean(KEY_DAILY_NOTIFICATION_ENABLED, true)
    }

    open fun setDailyNotificationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DAILY_NOTIFICATION_ENABLED, enabled).apply()
    }

    companion object {
        private const val KEY_TRIAL_START = "key_trial_start"
        private const val KEY_TRIAL_START_UPTIME = "key_trial_start_uptime"
        private const val KEY_IS_SUBSCRIBED = "key_is_subscribed"
        private const val KEY_PURCHASE_TOKEN = "key_purchase_token"
        private const val KEY_CACHED_PRICE = "key_cached_price"
        private const val KEY_AUTO_CLEANUP_ENABLED = "key_auto_cleanup_enabled"
        private const val KEY_CLEANUP_INTERVAL = "key_cleanup_interval"
        private const val KEY_LAST_CLEANUP_TIME = "key_last_cleanup_time"
        private const val KEY_DAILY_NOTIFICATION_ENABLED = "key_daily_notification_enabled"
    }
}
