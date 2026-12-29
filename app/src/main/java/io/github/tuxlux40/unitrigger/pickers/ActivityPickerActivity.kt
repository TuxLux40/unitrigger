package io.github.tuxlux40.unitrigger.pickers

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import io.github.tuxlux40.unitrigger.parcelableCompat
import java.util.concurrent.Executors

class ActivityPickerActivity : BasePickerActivity() {

    companion object {
        const val EXTRA_APP_INFO = "app_info"
    }

    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appInfo = intent.extras?.parcelableCompat<ActivityInfo>(EXTRA_APP_INFO)
        if (appInfo != null) {
            setHeader(appInfo)
            setLoading(true)
            executor.execute {
                val result = loadActivities(appInfo)
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    result.fold(
                        onSuccess = {
                            setListItems(it)
                            setLoading(false)
                        },
                        onFailure = { error ->
                            Toast.makeText(this, error.localizedMessage, Toast.LENGTH_SHORT).show()
                            setLoading(false)
                        }
                    )
                }
            }
        }
    }

    override fun onItemClick(item: ActivityInfo) {
        val intent = Intent()
        intent.putExtra(AppPickerActivity.EXTRA_PICKED_CONTENT, item)
        setResult(Activity.RESULT_OK, intent)
        finish()
    }

    private fun loadActivities(activityInfo: ActivityInfo): Result<Array<ActivityInfo>> {
        return try {
            val info = packageManager.getPackageInfo(activityInfo.packageName, PackageManager.GET_ACTIVITIES)
            val activities = info.activities
                ?.sortedBy { it.loadLabel(packageManager).toString().lowercase() }
                ?.toTypedArray()
                ?: emptyArray()
            Result.success(activities)
        } catch (e: PackageManager.NameNotFoundException) {
            Result.failure(e)
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
