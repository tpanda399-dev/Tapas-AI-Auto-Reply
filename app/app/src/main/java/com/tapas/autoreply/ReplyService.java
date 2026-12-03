package com.tapas.autoreply;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.RemoteInput;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.HashMap;
import java.util.Locale;

public class ReplyService extends NotificationListenerService {

    private final HashMap<String, Long> recent =
        new HashMap<>();

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {

        String pkg = sbn.getPackageName();

        if (!pkg.equals("com.whatsapp") &&
            !pkg.equals("com.whatsapp.w4b")) {
            return;
        }

        SharedPreferences prefs =
            getSharedPreferences("config", MODE_PRIVATE);

        if (!prefs.getBoolean("enabled", false)) {
            return;
        }

        Notification notification = sbn.getNotification();

        if (notification == null ||
            notification.actions == null ||
            notification.extras == null) {
            return;
        }

        if ((notification.flags &
            Notification.FLAG_GROUP_SUMMARY) != 0) {
            return;
        }

        Bundle extras = notification.extras;

        if (extras.getBoolean(
            "android.isGroupConversation", false)) {
            return;
        }

        CharSequence text =
            extras.getCharSequence(Notification.EXTRA_TEXT);

        if (text == null) return;

        String message = text.toString()
            .trim().toLowerCase(Locale.ROOT);

        if (!message.equals("hi") &&
            !message.equals("hello") &&
            !message.equals("hey") &&
            !message.equals("হাই") &&
            !message.equals("হ্যালো") &&
            !message.equals("নমস্কার")) {
            return;
        }

        String reply = prefs.getString(
            "reply", "নমস্কার, বলুন 😊");

        if (reply.trim().isEmpty()) return;

        long now = System.currentTimeMillis();

        recent.entrySet().removeIf(
            entry -> now - entry.getValue() > 60000
        );

        String key = sbn.getKey() + "|" + message;

        if (recent.containsKey(key)) return;

        for (Notification.Action action :
            notification.actions) {

            RemoteInput[] inputs =
                action.getRemoteInputs();

            if (inputs == null || inputs.length == 0 ||
                action.actionIntent == null) {
                continue;
            }

            for (RemoteInput input : inputs) {

                if (!input.getAllowFreeFormInput()) {
                    continue;
                }

                Intent intent = new Intent();
                Bundle bundle = new Bundle();

                bundle.putCharSequence(
                    input.getResultKey(), reply);

                RemoteInput.addResultsToIntent(
                    inputs, intent, bundle);

                try {
                    recent.put(key, now);

                    action.actionIntent.send(
                        this, 0, intent);

                    return;

                } catch (PendingIntent.CanceledException e) {
                    recent.remove(key);
                }
            }
        }
    }
}

