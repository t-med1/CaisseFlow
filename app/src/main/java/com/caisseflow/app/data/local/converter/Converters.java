package com.caisseflow.app.data.local.converter;

import androidx.room.TypeConverter;

import com.caisseflow.app.domain.model.ClosureStatus;
import com.caisseflow.app.domain.model.OperationStatus;
import com.caisseflow.app.domain.model.OperationType;
import com.caisseflow.app.domain.model.RateSource;
import com.caisseflow.app.domain.model.SyncStatus;
import com.caisseflow.app.domain.model.UserRole;

import java.math.BigDecimal;

public class Converters {

    @TypeConverter
    public static BigDecimal fromBigDecimalString(String value) {
        return value == null ? null : new BigDecimal(value);
    }

    @TypeConverter
    public static String bigDecimalToString(BigDecimal value) {
        return value == null ? null : value.toPlainString();
    }

    @TypeConverter
    public static OperationType toOperationType(String value) {
        return value == null ? null : OperationType.valueOf(value);
    }

    @TypeConverter
    public static String fromOperationType(OperationType value) {
        return value == null ? null : value.name();
    }

    @TypeConverter
    public static OperationStatus toOperationStatus(String value) {
        return value == null ? null : OperationStatus.valueOf(value);
    }

    @TypeConverter
    public static String fromOperationStatus(OperationStatus value) {
        return value == null ? null : value.name();
    }

    @TypeConverter
    public static SyncStatus toSyncStatus(String value) {
        return value == null ? null : SyncStatus.valueOf(value);
    }

    @TypeConverter
    public static String fromSyncStatus(SyncStatus value) {
        return value == null ? null : value.name();
    }

    @TypeConverter
    public static UserRole toUserRole(String value) {
        return value == null ? null : UserRole.valueOf(value);
    }

    @TypeConverter
    public static String fromUserRole(UserRole value) {
        return value == null ? null : value.name();
    }

    @TypeConverter
    public static ClosureStatus toClosureStatus(String value) {
        return value == null ? null : ClosureStatus.valueOf(value);
    }

    @TypeConverter
    public static String fromClosureStatus(ClosureStatus value) {
        return value == null ? null : value.name();
    }

    @TypeConverter
    public static RateSource toRateSource(String value) {
        return value == null ? null : RateSource.valueOf(value);
    }

    @TypeConverter
    public static String fromRateSource(RateSource value) {
        return value == null ? null : value.name();
    }
}
