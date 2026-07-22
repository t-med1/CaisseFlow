package com.caisseflow.app.ui.settings;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.UserEntity;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.repository.AuthRepository;

public class SettingsViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final SessionManager sessionManager;

    public SettingsViewModel(AuthRepository authRepository, SessionManager sessionManager) {
        this.authRepository = authRepository;
        this.sessionManager = sessionManager;
    }

    public LiveData<UserEntity> observeCurrentUser() {
        return authRepository.observeCurrentUser();
    }

    public boolean isBiometricEnabled() {
        return authRepository.isBiometricEnabled();
    }

    public void setBiometricEnabled(boolean enabled) {
        authRepository.setBiometricEnabled(enabled);
    }

    public int getThemeMode() {
        return sessionManager.getThemeMode();
    }

    public void setThemeMode(int mode) {
        sessionManager.setThemeMode(mode);
    }

    public long getLastSyncAt() {
        return sessionManager.getLastSyncAt();
    }

    public void logout() {
        authRepository.logout();
    }
}
