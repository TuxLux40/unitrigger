package io.github.tuxlux40.unitrigger.pickers

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import io.github.tuxlux40.unitrigger.R
import java.util.Locale
import java.util.concurrent.Executors

class AppPickerActivity : BasePickerActivity() {

    companion object {
        const val PICK_TYPE_APP = "pick_type_app"
        const val PICK_TYPE_SHORTCUT = "pick_type_shortcut"
        const val EXTRA_PICK_TYPE = "pick_type"
        const val EXTRA_LABEL = "label"
        const val EXTRA_PICKED_CONTENT = "result"
    }

    private var pickType: String = PICK_TYPE_APP
    private val executor = Executors.newSingleThreadExecutor()

    private val activityPickerLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            setResult(Activity.RESULT_OK, result.data)
            finish()
        }
    }

    private val shortcutConfigLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            setResult(Activity.RESULT_OK, result.data)
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pickType = intent.extras?.getString(EXTRA_PICK_TYPE) ?: PICK_TYPE_APP
        val label = intent.extras?.getString(EXTRA_LABEL)
        title = label ?: getString(R.string.choose_app)

        val queryIntent = if (pickType == PICK_TYPE_SHORTCUT) {
            Intent(Intent.ACTION_CREATE_SHORTCUT)
        } else {
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        }

        setLoading(true)
        executor.execute {
            val items = loadActivities(queryIntent)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                setListItems(items)
                setLoading(false)
            }
        }
    }

    private fun loadActivities(queryIntent: Intent): Array<ActivityInfo> {
        val itemList = packageManager.queryIntentActivities(queryIntent, 0)
        return itemList
            .map { it.activityInfo }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
            .toTypedArray()
    }

    override fun onItemClick(item: ActivityInfo) {
        if (pickType == PICK_TYPE_APP) {
            val intent = Intent(this, ActivityPickerActivity::class.java)
            intent.putExtra(ActivityPickerActivity.EXTRA_APP_INFO, item)
            activityPickerLauncher.launch(intent)
        } else if (pickType == PICK_TYPE_SHORTCUT) {
            launchShortcutConfig(item)
        }
    }

    private fun launchShortcutConfig(info: ActivityInfo) {
        try {
            val intent = Intent(Intent.ACTION_CREATE_SHORTCUT)
            intent.setClassName(info.packageName, info.name)
            shortcutConfigLauncher.launch(intent)
        } catch (e: SecurityException) {
            e.printStackTrace()
        } catch (e: ActivityNotFoundException) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
