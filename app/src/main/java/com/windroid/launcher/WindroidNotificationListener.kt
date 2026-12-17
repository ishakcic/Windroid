package com.windroid.launcher

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class WindroidNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Ileride Hilt EntryPoint ile LauncherViewModel / NotificationRepository akisina baglanir
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = Unit
}
