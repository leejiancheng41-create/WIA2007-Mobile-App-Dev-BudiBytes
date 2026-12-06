package com.um.rainguard.alerts;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.um.rainguard.data.model.Alert;
import com.um.rainguard.data.model.AlertLevel;
import com.um.rainguard.data.model.Result;
import com.um.rainguard.data.model.User;
import com.um.rainguard.database.AlertDao;
import com.um.rainguard.database.RainGuardDatabase;
import com.um.rainguard.database.UserDao;

import java.util.ArrayList;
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
        MediatorLiveData<List<Alert>> filtered = new MediatorLiveData<>();
        LiveData<List<Alert>> source = alertDao.observeActiveUnexpired(System.currentTimeMillis());
        filtered.addSource(source, alerts -> {
            long now = System.currentTimeMillis();
            List<Alert> result = filterActiveAlerts(alerts, subscribedZones, now);
            dispatchEmergencyAlerts(result);
            filtered.setValue(result);
        });
        return filtered;
    }

    public LiveData<List<Alert>> getActiveAlertsForUser(@Nullable User user) {
        MediatorLiveData<List<Alert>> filtered = new MediatorLiveData<>();
        LiveData<List<Alert>> source = alertDao.observeActiveUnexpired(System.currentTimeMillis());
        filtered.addSource(source, alerts -> {
            long now = System.currentTimeMillis();
            List<Alert> result = filterActiveAlertsForUser(alerts, user, now);
            dispatchEmergencyAlerts(result);
            filtered.setValue(result);
        });
        return filtered;
    }

    public List<Alert> filterActiveAlerts(@Nullable List<Alert> alerts,
                                          @Nullable List<String> subscribedZones,
                                          long nowMillis) {
        if (alerts == null || alerts.isEmpty()) {
            return Collections.emptyList();
        }
        List<Alert> out = new ArrayList<>();
        for (Alert alert : alerts) {
            if (alert == null || !alert.isActive) continue;
            if (isAlertExpired(alert, nowMillis)) continue;
            if (!matchesSubscribedZones(alert, subscribedZones)) continue;
            out.add(alert);
        }
        return out;
    }

    public List<Alert> filterActiveAlertsForUser(@Nullable List<Alert> alerts,
                                                 @Nullable User user,
                                                 long nowMillis) {
        if (alerts == null || alerts.isEmpty()) {
            return Collections.emptyList();
        }
        List<Alert> out = new ArrayList<>();
        for (Alert alert : alerts) {
            if (alert == null || !alert.isActive) continue;
            if (isAlertExpired(alert, nowMillis)) continue;
            if (!matchesUserPreferences(alert, user)) continue;
            out.add(alert);
        }
        return out;
    }

    private void dispatchEmergencyAlerts(@NonNull List<Alert> alerts) {
        for (Alert alert : alerts) {
            if (alert.level == AlertLevel.EMERGENCY) {
                notificationDispatcher.dispatchEmergencyNotification(alert);
            }
        }
    }

    public Result<Alert> getAlertDetails(@NonNull String alertId) {
        String trimmed = alertId.trim();
        if (trimmed.isEmpty()) {
            return Result.failure("Alert ID is required.");
        }
        Alert alert = alertDao.getById(trimmed);
        if (alert == null) {
            return Result.failure("Alert not found.");
        }
        return Result.success(alert);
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
        return alert.expiresAt != null && alert.expiresAt <= nowMillis;
    }

    public boolean matchesSubscribedZones(@NonNull Alert alert, @Nullable List<String> subscribedZones) {
        List<String> areas = alert.areas();
        if (areas.isEmpty()) {
            return true;
        }
        if (subscribedZones == null) {
            return true;
        }
        if (subscribedZones.isEmpty()) {
            return false;
        }
        for (String area : areas) {
            for (String zone : subscribedZones) {
                if (zone != null && area.equalsIgnoreCase(zone.trim())) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean matchesUserPreferences(@NonNull Alert alert, @Nullable User user) {
        if (user == null || user.role.isAdmin()) {
            return true;
        }
        if (!matchesSubscribedZones(alert, user.zones())) {
            return false;
        }
        if (alert.level == AlertLevel.EMERGENCY) {
            return true;
        }
        if (alert.level == AlertLevel.SEVERE && !user.notifyHeavyRain) {
            return false;
        }
        if (alert.level == AlertLevel.ADVISORY && !user.notifyFlashFlood) {
            return false;
        }
        return true;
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
