package io.github.tuxlux40.unitrigger

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.EditText
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceManager
import androidx.preference.SwitchPreferenceCompat
import io.github.tuxlux40.unitrigger.pickers.AppPickerActivity
import io.github.tuxlux40.unitrigger.pickers.AppPickerActivity.Companion.EXTRA_PICKED_CONTENT

class UniTriggerPreferenceFragment : PreferenceFragmentCompat() {

    companion object {
        const val KEY_APP_LAUNCH_TYPE = "launch_type"
        const val KEY_APP_LAUNCH_VALUE = "launch_value"
        const val KEY_APP_ACTIVE_SUMMARY = "summary"
        const val KEY_BRIGHTNESS_LOW = "brightness_low"

        const val SWITCH_KEY_APP = "action_app"
        const val SWITCH_KEY_SHORTCUT = "action_shortcut"
        const val SWITCH_KEY_WEB = "action_web"
        const val SWITCH_KEY_FLASHLIGHT = "action_flashlight"
        const val SWITCH_KEY_RECENTS = "action_recents"
        const val SWITCH_KEY_BRIGHTNESS = "action_brightness"
        const val SWITCH_KEY_BACK = "action_back"
    }

    private lateinit var sharedPreferences: SharedPreferences
    private val switches = HashMap<String, SwitchPreferenceCompat>()

    private val appPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val appData = result.data?.parcelableExtraCompat<ActivityInfo>(EXTRA_PICKED_CONTENT)
            if (appData != null) {
                val label = appData.loadLabel(requireContext().packageManager).toString()
                switches[SWITCH_KEY_APP]?.summary = label
                val activityIntent = Intent()
                activityIntent.setClassName(appData.packageName, appData.name)
                saveSettings(activityIntent.toUri(Intent.URI_INTENT_SCHEME), label)
            } else {
                clearSelection()
            }
        } else {
            clearSelection()
        }
    }

    private val shortcutPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val shortcutIntent = result.data?.parcelableExtraCompat<Intent>(Intent.EXTRA_SHORTCUT_INTENT)
            val shortcutName = result.data?.getStringExtra(Intent.EXTRA_SHORTCUT_NAME)
            if (shortcutIntent != null) {
                switches[SWITCH_KEY_SHORTCUT]?.summary = shortcutName
                saveSettings(shortcutIntent.toUri(Intent.URI_INTENT_SCHEME), shortcutName)
            } else {
                clearSelection()
            }
        } else {
            clearSelection()
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.pref_general, rootKey)
        val prefCategory = preferenceScreen.getPreference(0) as PreferenceGroup
        for (i in 0 until prefCategory.preferenceCount) {
            val pref = prefCategory.getPreference(i)
            if (pref is SwitchPreferenceCompat) {
                switches[pref.key] = pref
            }
        }
        val currentSwitch = sharedPreferences.getString(KEY_APP_LAUNCH_TYPE, "")
        val summary = sharedPreferences.getString(KEY_APP_ACTIVE_SUMMARY, "")
        switches[currentSwitch]?.isChecked = true
        switches[currentSwitch]?.summary = summary
        refreshAccessibilitySummaries()
    }

    override fun onPreferenceTreeClick(preference: Preference): Boolean {
        val switch = preference as? SwitchPreferenceCompat
            ?: return super.onPreferenceTreeClick(preference)
        uncheckAllSwitchesBut(switch.key)
        val editor = sharedPreferences.edit()
        if (switch.isChecked) {
            editor.putString(KEY_APP_LAUNCH_TYPE, switch.key)
            editor.remove(KEY_APP_ACTIVE_SUMMARY)
            editor.apply()
            when (switch.key) {
                SWITCH_KEY_APP -> appPickerLauncher.launch(pickerIntent(AppPickerActivity.PICK_TYPE_APP, R.string.choose_app))
                SWITCH_KEY_SHORTCUT -> shortcutPickerLauncher.launch(pickerIntent(AppPickerActivity.PICK_TYPE_SHORTCUT, R.string.choose_shortcut))
                SWITCH_KEY_BRIGHTNESS -> askForBrightnessPermission()
                SWITCH_KEY_WEB -> showWebDialog { setLaunchUrl(it) }
                SWITCH_KEY_BACK, SWITCH_KEY_RECENTS -> refreshAccessibilitySummaries()
            }
        } else {
            editor.remove(KEY_APP_LAUNCH_TYPE)
            editor.remove(KEY_APP_LAUNCH_VALUE)
            editor.remove(KEY_APP_ACTIVE_SUMMARY)
            editor.apply()
            switch.summary = null
        }
        return super.onPreferenceTreeClick(preference)
    }

    override fun onResume() {
        super.onResume()
        val brightnessSwitch = switches[SWITCH_KEY_BRIGHTNESS]
        if (!Settings.System.canWrite(requireContext()) && brightnessSwitch?.isChecked == true) {
            brightnessSwitch.isChecked = false
            if (sharedPreferences.getString(KEY_APP_LAUNCH_TYPE, null) == SWITCH_KEY_BRIGHTNESS) {
                sharedPreferences.edit()
                    .remove(KEY_APP_LAUNCH_TYPE)
                    .remove(KEY_APP_LAUNCH_VALUE)
                    .remove(KEY_APP_ACTIVE_SUMMARY)
                    .apply()
            }
        }
        refreshAccessibilitySummaries()
    }

    private fun pickerIntent(type: String, label: Int): Intent {
        return Intent(requireContext(), AppPickerActivity::class.java)
            .putExtra(AppPickerActivity.EXTRA_LABEL, getString(label))
            .putExtra(AppPickerActivity.EXTRA_PICK_TYPE, type)
    }

    private fun refreshAccessibilitySummaries() {
        val enabled = UniTriggerAccessibilityService.isEnabled(requireContext())
        for (key in listOf(SWITCH_KEY_BACK, SWITCH_KEY_RECENTS)) {
            val pref = switches[key] ?: continue
            if (pref.isChecked && !enabled) {
                pref.setSummary(R.string.accessibility_required_summary)
            } else if (pref.isChecked) {
                pref.summary = null
            }
        }
    }

    private fun askForBrightnessPermission() {
        if (!Settings.System.canWrite(requireContext())) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            intent.data = Uri.parse("package:" + requireContext().packageName)
            startActivity(intent)
        }
    }

    private fun showWebDialog(onInput: (String) -> Unit) {
        val context = context ?: return
        val input = EditText(context)
        input.hint = getString(R.string.web_hint)
        input.setSingleLine()
        val padding = (20 * resources.displayMetrics.density).toInt()
        val container = android.widget.FrameLayout(context)
        container.setPadding(padding, padding / 2, padding, 0)
        container.addView(input)
        AlertDialog.Builder(context)
            .setTitle(R.string.enter_url)
            .setView(container)
            .setPositiveButton(R.string.ok) { dialog, _ ->
                onInput(input.text.toString())
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel) { dialog, _ ->
                switches[SWITCH_KEY_WEB]?.isChecked = false
                dialog.cancel()
            }
            .setOnCancelListener {
                switches[SWITCH_KEY_WEB]?.isChecked = false
            }
            .show()
    }

    private fun uncheckAllSwitchesBut(key: String) {
        for ((entryKey, pref) in switches) {
            if (entryKey != key) {
                pref.isChecked = false
                pref.summary = ""
            }
        }
    }

    private fun clearSelection() {
        switches.values.forEach {
            it.isChecked = false
            it.summary = ""
        }
        sharedPreferences.edit()
            .remove(KEY_APP_LAUNCH_TYPE)
            .remove(KEY_APP_LAUNCH_VALUE)
            .remove(KEY_APP_ACTIVE_SUMMARY)
            .apply()
    }

    private fun setLaunchUrl(url: String) {
        switches[SWITCH_KEY_WEB]?.summary = url
        saveSettings(url, url)
    }

    private fun saveSettings(launchValue: String?, summary: String?) {
        sharedPreferences.edit()
            .putString(KEY_APP_LAUNCH_VALUE, launchValue)
            .putString(KEY_APP_ACTIVE_SUMMARY, summary)
            .apply()
    }
}
