package com.caisseflow.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.caisseflow.app.data.local.entity.ExchangeRateEntity;

import java.util.List;

@Dao
public interface ExchangeRateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ExchangeRateEntity rate);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ExchangeRateEntity> rates);

    @Query("SELECT * FROM exchange_rates WHERE base_code = :baseCode AND target_code = :targetCode LIMIT 1")
    ExchangeRateEntity getRateSync(String baseCode, String targetCode);

    @Query("SELECT * FROM exchange_rates WHERE base_code = :baseCode AND target_code = :targetCode LIMIT 1")
    LiveData<ExchangeRateEntity> observeRate(String baseCode, String targetCode);

    @Query("SELECT * FROM exchange_rates WHERE base_code = :baseCode ORDER BY target_code ASC")
    LiveData<List<ExchangeRateEntity>> observeRatesForBase(String baseCode);

    @Query("SELECT * FROM exchange_rates ORDER BY fetched_at DESC")
    LiveData<List<ExchangeRateEntity>> observeAll();

    @Query("SELECT MAX(fetched_at) FROM exchange_rates")
    long getLastFetchTimestamp();
}
