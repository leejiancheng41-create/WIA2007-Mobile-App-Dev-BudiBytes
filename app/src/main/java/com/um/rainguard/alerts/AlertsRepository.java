package com.um.rainguard.alerts;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.um.rainguard.data.model.Alert;
import com.um.rainguard.data.model.AlertLevel;
import com.um.rainguard.data.model.Result;
import com.um.rainguard.data.model.User;
import com.um.rainguard.database.AlertDao;
import com.um.rainguard.database.RainGuardDatabase;
import com.um.rainguard.database.UserDao;

import java.util.Collections;
import java.util.List;

public class AlertsRepository {

    private static volatile AlertsRepository instance;

    private final AlertDao alertDao;
    private final UserDao userDao;
    private final AlertNotificationDispatcher notificationDispatcher;

    public AlertsRepository(@NonNull AlertDao alertDao,
                            @NonNull UserDao userDao,
                            @NonNull AlertNotificationDispatcher notificationDispatcher) {
        this.alertDao = alertDao;
        this.userDao = userDao;
        this.notificationDispatcher = notificationDispatcher;
    }

    public static AlertsRepository getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (AlertsRepository.class) {
                if (instance == null) {
                    RainGuardDatabase db = RainGuardDatabase.getInstance(context);
                    instance = new AlertsRepository(
                            db.alertDao(),
                            db.userDao(),
                            new AlertNotificationDispatcher(context)
                    );
                }
            }
        }
        return instance;
    }

    public LiveData<List<Alert>> getActiveAlerts(@Nullable List<String> subscribedZones) {
        return new MutableLiveData<>(Collections.emptyList());
    }

    public Result<Alert> getAlertDetails(@NonNull String alertId) {
        return Result.failure("Not implemented");
    }

    public Result<String> createAlert(@NonNull String adminId,
                                      @NonNull String title,
                                      @NonNull String message,
                                      @NonNull AlertLevel level,
                                      @Nullable List<String> affectedAreas,
                                      @Nullable List<String> precautions,
                                      @Nullable Long expiresAt) {
        return createAlert(adminId, title, message, level, affectedAreas, precautions, expiresAt, null);
    }

    public Result<String> createAlert(@NonNull String adminId,
                                      @NonNull String title,
                                      @NonNull String message,
                                      @NonNull AlertLevel level,
                                      @Nullable List<String> affectedAreas,
                                      @Nullable List<String> precautions,
                                      @Nullable Long expiresAt,
                                      @Nullable String relatedReportId) {
        return Result.failure("Not implemented");
    }

    public Result<Void> deactivateAlert(@NonNull String adminId, @NonNull String alertId) {
        return Result.failure("Not implemented");
    }

    public Result<AlertPreferences> getPreferences(@NonNull String userId) {
        return Result.failure("Not implemented");
    }

    public Result<User> savePreferences(@NonNull String userId,
                                        boolean notifyHeavyRain,
                                        boolean notifyFlashFlood,
                                        boolean weeklySummary,
                                        @NonNull List<String> zones) {
        return Result.failure("Not implemented");
    }

    public RiskOverview getRiskOverview() {
        return new RiskOverview("", "", 0L, Collections.emptyList());
    }

    public boolean isAlertExpired(@NonNull Alert alert, long nowMillis) {
        return false;
    }

    public boolean matchesSubscribedZones(@NonNull Alert alert, @Nullable List<String> subscribedZones) {
        return false;
    }

    public boolean areValidZones(@Nullable List<String> zones) {
        return false;
    }

    protected AlertDao getAlertDao() {
        return alertDao;
    }

    protected UserDao getUserDao() {
        return userDao;
    }

    protected AlertNotificationDispatcher getNotificationDispatcher() {
        return notificationDispatcher;
    }
}
