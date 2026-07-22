package com.caisseflow.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.caisseflow.app.data.local.entity.CashClosureEntity;

import java.util.List;

@Dao
public interface CashClosureDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CashClosureEntity closure);

    @Update
    void update(CashClosureEntity closure);

    @Query("SELECT * FROM cash_closures ORDER BY closure_date DESC, currency_code ASC")
    LiveData<List<CashClosureEntity>> observeAll();

    @Query("SELECT * FROM cash_closures WHERE id = :id LIMIT 1")
    LiveData<CashClosureEntity> observeById(String id);

    @Query("SELECT * FROM cash_closures WHERE id = :id LIMIT 1")
    CashClosureEntity getByIdSync(String id);

    @Query("SELECT * FROM cash_closures WHERE closure_date = :date AND currency_code = :currencyCode LIMIT 1")
    CashClosureEntity getForDateAndCurrencySync(String date, String currencyCode);

    @Query("SELECT * FROM cash_closures WHERE status = 'OUVERTE' ORDER BY closure_date DESC")
    LiveData<List<CashClosureEntity>> observeOpenClosures();

    @Query("SELECT COUNT(*) FROM cash_closures WHERE closure_date = :date AND status = 'CLOTUREE'")
    int countClosedForDateSync(String date);

    @Query("SELECT * FROM cash_closures WHERE sync_status = 'PENDING'")
    List<CashClosureEntity> getPendingSyncSync();
}
