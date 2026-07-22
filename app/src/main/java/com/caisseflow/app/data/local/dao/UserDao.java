package com.caisseflow.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.caisseflow.app.data.local.entity.UserEntity;

@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserEntity user);

    @Update
    void update(UserEntity user);

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    LiveData<UserEntity> observeByUid(String uid);

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    UserEntity getByUidSync(String uid);

    @Query("SELECT * FROM users ORDER BY name ASC")
    LiveData<java.util.List<UserEntity>> observeAll();
}
