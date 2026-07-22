package com.caisseflow.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.caisseflow.app.data.local.entity.CurrencyEntity;

import java.util.List;

@Dao
public interface CurrencyDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(CurrencyEntity currency);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAll(List<CurrencyEntity> currencies);

    @Update
    void update(CurrencyEntity currency);

    @Query("SELECT * FROM currencies WHERE active = 1 ORDER BY code ASC")
    LiveData<List<CurrencyEntity>> observeActive();

    @Query("SELECT * FROM currencies ORDER BY code ASC")
    LiveData<List<CurrencyEntity>> observeAll();

    @Query("SELECT * FROM currencies ORDER BY code ASC")
    List<CurrencyEntity> getAllSync();

    @Query("SELECT * FROM currencies WHERE code = :code LIMIT 1")
    CurrencyEntity getByCodeSync(String code);

    @Query("SELECT COUNT(*) FROM currencies")
    int countSync();
}
