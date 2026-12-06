package com.um.rainguard.alerts;

import android.content.Context;

import androidx.annotation.NonNull;

import com.um.rainguard.data.model.Alert;

public class AlertNotificationDispatcher {

    public static final String CHANNEL_EMERGENCY_ID = "rainguard_emergency_alerts";
    public static final String CHANNEL_GENERAL_ID = "rainguard_general_alerts";

    private final Context appContext;

    public AlertNotificationDispatcher(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
    }

    public Context getAppContext() {
        return appContext;
    }

    public void createNotificationChannels() {
    }

    public boolean shouldTriggerPush(@NonNull Alert alert) {
        return false;
    }

    public void dispatchEmergencyNotification(@NonNull Alert alert) {
    }

    public void cancelNotification(@NonNull String alertId) {
    }
}
