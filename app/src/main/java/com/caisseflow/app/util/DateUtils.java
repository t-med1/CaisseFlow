package com.caisseflow.app.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {

    private DateUtils() {
    }

    public static String formatDisplayDate(long millis) {
        return new SimpleDateFormat(Constants.DATE_FORMAT_DISPLAY, Locale.getDefault()).format(new Date(millis));
    }

    public static String formatDisplayDateTime(long millis) {
        return new SimpleDateFormat(Constants.DATE_TIME_FORMAT_DISPLAY, Locale.getDefault()).format(new Date(millis));
    }

    public static String isoDateFromMillis(long millis) {
        return new SimpleDateFormat(Constants.DATE_FORMAT_ISO, Locale.US).format(new Date(millis));
    }

    public static String todayIso() {
        return isoDateFromMillis(System.currentTimeMillis());
    }

    public static long startOfDay(long millis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(millis);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    public static long endOfDay(long millis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(millis);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTimeInMillis();
    }

    public static long startOfPeriod(int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -(days - 1));
        return startOfDay(calendar.getTimeInMillis());
    }
}
