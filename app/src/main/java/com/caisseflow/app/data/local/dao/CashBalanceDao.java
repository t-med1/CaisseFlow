package com.caisseflow.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.caisseflow.app.data.local.entity.CashBalanceEntity;

import java.util.List;

@Dao
public interface CashBalanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(CashBalanceEntity balance);

    @Query("SELECT * FROM cash_balances ORDER BY currency_code ASC")
    LiveData<List<CashBalanceEntity>> observeAll();

    @Query("SELECT * FROM cash_balances WHERE currency_code = :currencyCode LIMIT 1")
    CashBalanceEntity getByCurrencySync(String currencyCode);

    @Query("SELECT * FROM cash_balances WHERE currency_code = :currencyCode LIMIT 1")
    LiveData<CashBalanceEntity> observeByCurrency(String currencyCode);
}
