package com.caisseflow.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.caisseflow.app.data.local.converter.Converters;
import com.caisseflow.app.data.local.dao.CashBalanceDao;
import com.caisseflow.app.data.local.dao.CashClosureDao;
import com.caisseflow.app.data.local.dao.CurrencyDao;
import com.caisseflow.app.data.local.dao.ExchangeRateDao;
import com.caisseflow.app.data.local.dao.OperationDao;
import com.caisseflow.app.data.local.dao.UserDao;
import com.caisseflow.app.data.local.entity.CashBalanceEntity;
import com.caisseflow.app.data.local.entity.CashClosureEntity;
import com.caisseflow.app.data.local.entity.CurrencyEntity;
import com.caisseflow.app.data.local.entity.ExchangeRateEntity;
import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.data.local.entity.UserEntity;
import com.caisseflow.app.util.Constants;

@Database(
        entities = {
                UserEntity.class,
                CurrencyEntity.class,
                ExchangeRateEntity.class,
                OperationEntity.class,
                CashBalanceEntity.class,
                CashClosureEntity.class
        },
        version = Constants.DATABASE_VERSION,
        exportSchema = true
)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract UserDao userDao();

    public abstract CurrencyDao currencyDao();

    public abstract ExchangeRateDao exchangeRateDao();

    public abstract OperationDao operationDao();

    public abstract CashBalanceDao cashBalanceDao();

    public abstract CashClosureDao cashClosureDao();

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE cash_closures ADD COLUMN notes TEXT NOT NULL DEFAULT ''");
        }
    };

    public static AppDatabase getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    Constants.DATABASE_NAME)
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }
        return instance;
    }
}
