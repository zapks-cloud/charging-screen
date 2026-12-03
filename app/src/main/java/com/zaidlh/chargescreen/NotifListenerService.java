package com.zaidlh.chargescreen;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/** Feeds the charging lock screen with the active notifications. */
public class NotifListenerService extends NotificationListenerService {
    @Override public void onListenerConnected() { NotifCenter.refresh(this); }
    @Override public void onNotificationPosted(StatusBarNotification sbn) { NotifCenter.refresh(this); }
    @Override public void onNotificationRemoved(StatusBarNotification sbn) { NotifCenter.refresh(this); }
}
