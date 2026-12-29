package io.github.tuxlux40.unitrigger

import android.accessibilityservice.AccessibilityService
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceManager
import io.github.tuxlux40.unitrigger.UniTriggerPreferenceFragment.Companion.KEY_APP_LAUNCH_TYPE
import io.github.tuxlux40.unitrigger.UniTriggerPreferenceFragment.Companion.KEY_APP_LAUNCH_VALUE
import io.github.tuxlux40.unitrigger.UniTriggerPreferenceFragment.Companion.KEY_BRIGHTNESS_LOW
import io.github.tuxlux40.unitrigger.UniTriggerPreferenceFragment.Companion.SWITCH_KEY_APP
import io.github.tuxlux40.unitrigger.UniTriggerPreferenceFragment.Companion.SWITCH_KEY_BACK
import io.github.tuxlux40.unitrigger.UniTriggerPreferenceFragment.Companion.SWITCH_KEY_BRIGHTNESS
import io.github.tuxlux40.unitrigger.UniTriggerPreferenceFragment.Companion.SWITCH_KEY_FLASHLIGHT
import io.github.tuxlux40.unitrigger.UniTriggerPreferenceFragment.Companion.SWITCH_KEY_RECENTS
import io.github.tuxlux40.unitrigger.UniTriggerPreferenceFragment.Companion.SWITCH_KEY_SHORTCUT
import io.github.tuxlux40.unitrigger.UniTriggerPreferenceFragment.Companion.SWITCH_KEY_WEB
import java.net.URISyntaxException

class ActionLauncherActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this)
        val launchType = sharedPrefs.getString(KEY_APP_LAUNCH_TYPE, null)
        val launchValue = sharedPrefs.getString(KEY_APP_LAUNCH_VALUE, null)

        when (launchType) {
            SWITCH_KEY_FLASHLIGHT -> toggleFlashlight()
            SWITCH_KEY_BRIGHTNESS -> toggleBrightness()
            SWITCH_KEY_RECENTS -> runGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS)
            SWITCH_KEY_BACK -> runGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
            SWITCH_KEY_WEB -> openWebAddress(launchValue)
            SWITCH_KEY_SHORTCUT, SWITCH_KEY_APP -> launchUri(launchValue)
            else -> launchMainActivity()
        }
    }

    private fun launchMainActivity() {
        val i = Intent(this, MainActivity::class.java)
        finish()
        startActivity(i)
    }

    private fun launchUri(uri: String?) {
        if (uri == null) {
            launchMainActivity()
            return
        }
        try {
            val shortcut = Intent.parseUri(uri, 0)
            startActivity(shortcut)
            finish()
        } catch (e: URISyntaxException) {
            Log.w(TAG, "Stored launch intent is invalid", e)
            launchMainActivity()
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "Stored launch target is missing", e)
            Toast.makeText(this, R.string.error_launch_target, Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: SecurityException) {
            Log.w(TAG, "Stored launch target is not accessible", e)
            Toast.makeText(this, R.string.error_launch_target, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun toggleFlashlight() {
        val flashlightIntent = Intent(this, FlashlightService::class.java)
        try {
            ContextCompat.startForegroundService(this, flashlightIntent)
        } catch (e: RuntimeException) {
            Log.w(TAG, "Could not start flashlight service", e)
            Toast.makeText(this, R.string.error_flashlight, Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    /**
     * Back and Recents need an enabled accessibility service.
     * Hidden StatusBarManager reflection is blocked on Android 9 and later.
     */
    private fun runGlobalAction(action: Int) {
        if (UniTriggerAccessibilityService.perform(action)) {
            finish()
            return
        }
        Toast.makeText(this, R.string.error_accessibility_required, Toast.LENGTH_LONG).show()
        try {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "Accessibility settings are unavailable", e)
        }
        finish()
    }

    /**
     * Toggles brightness between a low level and maximum.
     * The direction is stored by UniTrigger, because some Android 12 devices report
     * a brightness value that makes a read-based toggle always jump to maximum
     * (upstream issue #5).
     */
    private fun toggleBrightness() {
        if (!Settings.System.canWrite(this)) {
            Toast.makeText(this, R.string.error_brightness_permission, Toast.LENGTH_LONG).show()
            launchMainActivity()
            return
        }
        val resolver = contentResolver
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        try {
            Settings.System.putInt(
                resolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            val currentlyLow = if (prefs.contains(KEY_BRIGHTNESS_LOW)) {
                prefs.getBoolean(KEY_BRIGHTNESS_LOW, false)
            } else {
                val brightness = Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS, 128)
                brightness <= LOW_BRIGHTNESS
            }
            val goLow = !currentlyLow
            val target = if (goLow) LOW_BRIGHTNESS else MAX_BRIGHTNESS
            Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, target)
            prefs.edit().putBoolean(KEY_BRIGHTNESS_LOW, goLow).apply()
            finish()
        } catch (e: Settings.SettingNotFoundException) {
            Log.e(TAG, getString(R.string.error_brightness), e)
            Toast.makeText(this, R.string.error_brightness, Toast.LENGTH_SHORT).show()
            launchMainActivity()
        }
    }

    private fun openWebAddress(url: String?) {
        if (url.isNullOrBlank()) {
            launchMainActivity()
            return
        }
        var finalUrl = url.trim()
        if (!finalUrl.startsWith("http://") && !finalUrl.startsWith("https://")) {
            finalUrl = "https://$finalUrl"
        }
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl)))
            finish()
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_launch_target, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    companion object {
        private const val TAG = "UniTrigger"
        private const val LOW_BRIGHTNESS = 10
        private const val MAX_BRIGHTNESS = 255
    }
}
