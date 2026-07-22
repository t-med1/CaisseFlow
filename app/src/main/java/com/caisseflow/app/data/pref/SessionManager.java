package com.caisseflow.app.data.pref;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.util.Constants;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class SessionManager {

    private static final String TAG = "SessionManager";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = createEncryptedPrefs(context.getApplicationContext());
    }

    private SharedPreferences createEncryptedPrefs(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            return EncryptedSharedPreferences.create(
                    context,
                    Constants.PREFS_FILE_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (GeneralSecurityException | IOException e) {

            Log.e(TAG, "Impossible de créer les préférences chiffrées, repli en clair.", e);
            return context.getSharedPreferences(Constants.PREFS_FILE_NAME + "_fallback", Context.MODE_PRIVATE);
        }
    }

    public void saveUserSession(String uid, String name, String email, UserRole role) {
        prefs.edit()
                .putString(Constants.PREF_KEY_USER_UID, uid)
                .putString(Constants.PREF_KEY_USER_NAME, name)
                .putString(Constants.PREF_KEY_USER_EMAIL, email)
                .putString(Constants.PREF_KEY_USER_ROLE, role != null ? role.name() : UserRole.AGENT_CAISSE.name())
                .putBoolean(Constants.PREF_KEY_SESSION_VALID, true)
                .apply();
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }

    public boolean isSessionValid() {
        return prefs.getBoolean(Constants.PREF_KEY_SESSION_VALID, false);
    }

    public String getUserUid() {
        return prefs.getString(Constants.PREF_KEY_USER_UID, null);
    }

    public String getUserName() {
        return prefs.getString(Constants.PREF_KEY_USER_NAME, "");
    }

    public String getUserEmail() {
        return prefs.getString(Constants.PREF_KEY_USER_EMAIL, "");
    }

    public UserRole getUserRole() {
        String raw = prefs.getString(Constants.PREF_KEY_USER_ROLE, UserRole.AGENT_CAISSE.name());
        try {
            return UserRole.valueOf(raw);
        } catch (IllegalArgumentException e) {
            return UserRole.AGENT_CAISSE;
        }
    }

    public void setBiometricEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_KEY_BIOMETRIC_ENABLED, enabled).apply();
    }

    public boolean isBiometricEnabled() {
        return prefs.getBoolean(Constants.PREF_KEY_BIOMETRIC_ENABLED, false);
    }

    public void setThemeMode(int mode) {
        prefs.edit().putInt(Constants.PREF_KEY_THEME_MODE, mode).apply();
    }

    public int getThemeMode() {
        return prefs.getInt(Constants.PREF_KEY_THEME_MODE, -1);
    }

    public void setLastSyncAt(long timestamp) {
        prefs.edit().putLong(Constants.PREF_KEY_LAST_SYNC_AT, timestamp).apply();
    }

    public long getLastSyncAt() {
        return prefs.getLong(Constants.PREF_KEY_LAST_SYNC_AT, 0L);
    }
}
