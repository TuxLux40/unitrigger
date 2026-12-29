package io.github.tuxlux40.unitrigger

import android.app.Application
import com.google.android.material.color.DynamicColors

class UniTriggerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
