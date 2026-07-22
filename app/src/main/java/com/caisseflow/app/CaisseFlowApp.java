package com.caisseflow.app;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.work.Configuration;

import com.caisseflow.app.di.AppContainer;
import com.caisseflow.app.notification.NotificationHelper;
import com.caisseflow.app.sync.SyncScheduler;

public class CaisseFlowApp extends Application implements Configuration.Provider {

    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();

        appContainer = new AppContainer(this);

        applyPersistedTheme();

        NotificationHelper.createNotificationChannel(this);

        appContainer.currencyRepository.seedDefaultCurrenciesIfEmpty();

        SyncScheduler.schedulePeriodicSync(this);
    }

    private void applyPersistedTheme() {
        int mode = appContainer.sessionManager.getThemeMode();
        if (mode != AppCompatDelegate.MODE_NIGHT_YES
                && mode != AppCompatDelegate.MODE_NIGHT_NO
                && mode != AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) {
            mode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    public AppContainer getAppContainer() {
        return appContainer;
    }

    @NonNull
    @Override
    public Configuration getWorkManagerConfiguration() {
        return new Configuration.Builder()
                .setMinimumLoggingLevel(BuildConfig.DEBUG ? android.util.Log.DEBUG : android.util.Log.ERROR)
                .build();
    }
}
