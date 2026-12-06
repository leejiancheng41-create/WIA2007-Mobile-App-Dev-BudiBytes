package com.um.rainguard.alerts;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.um.rainguard.data.model.Alert;
import com.um.rainguard.data.model.AlertLevel;
import com.um.rainguard.data.model.Result;
import com.um.rainguard.data.model.User;

import java.util.List;

public class AlertsViewModel extends AndroidViewModel {

    private final AlertsRepository repository;

    private final MutableLiveData<Result<Alert>> alertDetails = new MutableLiveData<>();
    private final MutableLiveData<Result<String>> createAlertResult = new MutableLiveData<>();
    private final MutableLiveData<Result<Void>> deactivateAlertResult = new MutableLiveData<>();
    private final MutableLiveData<Result<AlertPreferences>> preferences = new MutableLiveData<>();
    private final MutableLiveData<Result<User>> savePreferencesResult = new MutableLiveData<>();
    private final MutableLiveData<RiskOverview> riskOverview = new MutableLiveData<>();

    public AlertsViewModel(@NonNull Application application) {
        super(application);
        this.repository = AlertsRepository.getInstance(application);
    }

    public LiveData<List<Alert>> getActiveAlerts(@Nullable List<String> subscribedZones) {
        return repository.getActiveAlerts(subscribedZones);
    }

    public LiveData<Result<Alert>> getAlertDetails() {
        return alertDetails;
    }

    public void loadAlertDetails(@NonNull String alertId) {
    }

    public LiveData<Result<String>> getCreateAlertResult() {
        return createAlertResult;
    }

    public void createAlert(@NonNull String adminId,
                            @NonNull String title,
                            @NonNull String message,
                            @NonNull AlertLevel level,
                            @Nullable List<String> affectedAreas,
                            @Nullable List<String> precautions,
                            @Nullable Long expiresAt) {
    }

    public void createAlert(@NonNull String adminId,
                            @NonNull String title,
                            @NonNull String message,
                            @NonNull AlertLevel level,
                            @Nullable List<String> affectedAreas,
                            @Nullable List<String> precautions,
                            @Nullable Long expiresAt,
                            @Nullable String relatedReportId) {
    }

    public LiveData<Result<Void>> getDeactivateAlertResult() {
        return deactivateAlertResult;
    }

    public void deactivateAlert(@NonNull String adminId, @NonNull String alertId) {
    }

    public LiveData<Result<AlertPreferences>> getPreferences() {
        return preferences;
    }

    public void loadPreferences(@NonNull String userId) {
    }

    public LiveData<Result<User>> getSavePreferencesResult() {
        return savePreferencesResult;
    }

    public void savePreferences(@NonNull String userId,
                                boolean notifyHeavyRain,
                                boolean notifyFlashFlood,
                                boolean weeklySummary,
                                @NonNull List<String> zones) {
    }

    public LiveData<RiskOverview> getRiskOverview() {
        return riskOverview;
    }

    public void loadRiskOverview() {
    }
}
