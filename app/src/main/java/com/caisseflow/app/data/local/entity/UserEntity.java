package com.caisseflow.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.caisseflow.app.domain.model.UserRole;

@Entity(tableName = "users")
public class UserEntity {

    @PrimaryKey
    @NonNull
    private String uid = "";

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "email")
    private String email;

    @ColumnInfo(name = "role")
    private UserRole role;

    @ColumnInfo(name = "biometric_enabled")
    private boolean biometricEnabled;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    public UserEntity() {
    }

    @Ignore
    public UserEntity(@NonNull String uid, String name, String email, UserRole role,
                       boolean biometricEnabled, long createdAt) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.role = role;
        this.biometricEnabled = biometricEnabled;
        this.createdAt = createdAt;
    }

    @NonNull
    public String getUid() {
        return uid;
    }

    public void setUid(@NonNull String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public boolean isBiometricEnabled() {
        return biometricEnabled;
    }

    public void setBiometricEnabled(boolean biometricEnabled) {
        this.biometricEnabled = biometricEnabled;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
