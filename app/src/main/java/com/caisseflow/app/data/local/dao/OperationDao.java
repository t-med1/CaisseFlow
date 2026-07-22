package com.caisseflow.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.caisseflow.app.data.local.entity.OperationEntity;

import java.util.List;

@Dao
public interface OperationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(OperationEntity operation);

    @Update
    void update(OperationEntity operation);

    @Query("SELECT * FROM operations ORDER BY created_at DESC")
    LiveData<List<OperationEntity>> observeAll();

    @Query("SELECT * FROM operations WHERE id = :id LIMIT 1")
    LiveData<OperationEntity> observeById(String id);

    @Query("SELECT * FROM operations WHERE id = :id LIMIT 1")
    OperationEntity getByIdSync(String id);

    @Query("SELECT * FROM operations " +
            "WHERE (:typeFilter = 'ALL' OR type = :typeFilter) " +
            "AND (:query = '' OR client_name LIKE '%' || :query || '%' OR CAST(amount AS TEXT) LIKE '%' || :query || '%') " +
            "AND created_at BETWEEN :fromMillis AND :toMillis " +
            "ORDER BY created_at DESC")
    LiveData<List<OperationEntity>> observeFiltered(String typeFilter, String query, long fromMillis, long toMillis);

    @Query("SELECT * FROM operations WHERE sync_status = 'PENDING'")
    List<OperationEntity> getPendingSyncSync();

    @Query("SELECT * FROM operations WHERE created_at BETWEEN :fromMillis AND :toMillis AND status = 'VALIDEE'")
    List<OperationEntity> getValidatedBetweenSync(long fromMillis, long toMillis);

    @Query("SELECT * FROM operations WHERE created_at BETWEEN :fromMillis AND :toMillis AND status = 'VALIDEE' ORDER BY created_at DESC")
    LiveData<List<OperationEntity>> observeValidatedBetween(long fromMillis, long toMillis);

    @Query("SELECT COUNT(*) FROM operations WHERE sync_status = 'PENDING'")
    LiveData<Integer> observePendingSyncCount();

    @Query("SELECT COUNT(*) FROM operations WHERE sync_status = 'CONFLICT'")
    LiveData<Integer> observeConflictCount();

    @Query("SELECT * FROM operations ORDER BY created_at DESC LIMIT :limit")
    LiveData<List<OperationEntity>> observeRecent(int limit);
}
