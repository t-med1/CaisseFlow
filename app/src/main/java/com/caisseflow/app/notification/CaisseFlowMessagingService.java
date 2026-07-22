package com.caisseflow.app.notification;

import androidx.annotation.NonNull;

import com.caisseflow.app.util.Constants;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

public class CaisseFlowMessagingService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        String title;
        String body;
        int notificationId;

        Map<String, String> data = remoteMessage.getData();
        String alertType = data != null ? data.get("alertType") : null;

        if ("DISCREPANCY".equals(alertType)) {
            notificationId = Constants.NOTIF_ID_DISCREPANCY;
        } else if ("SYNC_CONFLICT".equals(alertType)) {
            notificationId = Constants.NOTIF_ID_SYNC_CONFLICT;
        } else {
            notificationId = Constants.NOTIF_ID_CLOSURE_PENDING;
        }

        if (remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification().getTitle();
            body = remoteMessage.getNotification().getBody();
        } else {
            title = data != null ? data.get("title") : "CaisseFlow";
            body = data != null ? data.get("body") : "";
        }

        NotificationHelper.createNotificationChannel(this);
        NotificationHelper.showNotification(this, notificationId, title, body);
    }

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);

    }
}
