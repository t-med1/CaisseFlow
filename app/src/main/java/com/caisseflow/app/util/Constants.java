package com.caisseflow.app.util;

public final class Constants {

    private Constants() {
    }

    public static final String DATABASE_NAME = "caisseflow.db";
    public static final int DATABASE_VERSION = 2;

    public static final String PREFS_FILE_NAME = "caisseflow_session_prefs";
    public static final String PREF_KEY_USER_UID = "pref_user_uid";
    public static final String PREF_KEY_USER_NAME = "pref_user_name";
    public static final String PREF_KEY_USER_EMAIL = "pref_user_email";
    public static final String PREF_KEY_USER_ROLE = "pref_user_role";
    public static final String PREF_KEY_BIOMETRIC_ENABLED = "pref_biometric_enabled";
    public static final String PREF_KEY_SESSION_VALID = "pref_session_valid";
    public static final String PREF_KEY_THEME_MODE = "pref_theme_mode";
    public static final String PREF_KEY_LAST_SYNC_AT = "pref_last_sync_at";

    public static final String FIREBASE_DATABASE_URL = "https://caisseflow-default-rtdb.europe-west1.firebasedatabase.app";
    public static final String FB_NODE_USERS = "users";
    public static final String FB_NODE_OPERATIONS = "operations";
    public static final String FB_NODE_CASH_CLOSURES = "cash_closures";
    public static final String FB_NODE_CASH_BALANCES = "cash_balances";

    public static final String WORK_NAME_PERIODIC_SYNC = "caisseflow_periodic_sync";
    public static final String WORK_NAME_ONE_TIME_SYNC = "caisseflow_one_time_sync";
    public static final long SYNC_INTERVAL_MINUTES = 15L;

    public static final int NOTIF_ID_CLOSURE_PENDING = 1001;
    public static final int NOTIF_ID_DISCREPANCY = 1002;
    public static final int NOTIF_ID_SYNC_CONFLICT = 1003;

    public static final String DATE_FORMAT_DISPLAY = "dd/MM/yyyy";
    public static final String DATE_TIME_FORMAT_DISPLAY = "dd/MM/yyyy HH:mm";
    public static final String DATE_FORMAT_ISO = "yyyy-MM-dd";

    public static final String DEFAULT_BASE_CURRENCY = "MAD";

    public static final double MIN_OPERATION_AMOUNT = 0.01;
}
