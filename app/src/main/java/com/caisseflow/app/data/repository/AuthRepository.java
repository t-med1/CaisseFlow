package com.caisseflow.app.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.caisseflow.app.data.local.dao.UserDao;
import com.caisseflow.app.data.local.entity.UserEntity;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.remote.firebase.FirebaseAuthManager;
import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.util.AppExecutors;
import com.caisseflow.app.util.Constants;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AuthRepository {

    public interface AuthResultCallback {
        void onSuccess(UserEntity user);

        void onError(String message);
    }

    private final FirebaseAuthManager firebaseAuthManager;
    private final UserDao userDao;
    private final SessionManager sessionManager;
    private final AppExecutors executors;

    public AuthRepository(FirebaseAuthManager firebaseAuthManager, UserDao userDao,
                           SessionManager sessionManager, AppExecutors executors) {
        this.firebaseAuthManager = firebaseAuthManager;
        this.userDao = userDao;
        this.sessionManager = sessionManager;
        this.executors = executors;
    }

    public boolean isLoggedIn() {
        return firebaseAuthManager.isLoggedIn() && sessionManager.isSessionValid();
    }

    public boolean isBiometricEnabled() {
        return sessionManager.isBiometricEnabled();
    }

    public void setBiometricEnabled(boolean enabled) {
        sessionManager.setBiometricEnabled(enabled);
    }

    public LiveData<UserEntity> observeCurrentUser() {
        String uid = sessionManager.getUserUid();
        return userDao.observeByUid(uid != null ? uid : "");
    }

    public void login(String email, String password, AuthResultCallback callback) {
        firebaseAuthManager.login(email, password, new FirebaseAuthManager.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser firebaseUser) {
                fetchProfileAndPersist(firebaseUser, callback);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void register(String name, String email, String password, UserRole role, AuthResultCallback callback) {
        firebaseAuthManager.register(name, email, password, role, new FirebaseAuthManager.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser firebaseUser) {
                UserEntity entity = new UserEntity(firebaseUser.getUid(), name, email, role,
                        false, System.currentTimeMillis());
                persistAndComplete(entity, callback);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    private void fetchProfileAndPersist(FirebaseUser firebaseUser, AuthResultCallback callback) {
        FirebaseDatabase.getInstance(Constants.FIREBASE_DATABASE_URL).getReference(Constants.FB_NODE_USERS)
                .child(firebaseUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String name = snapshot.child("name").getValue(String.class);
                        String roleRaw = snapshot.child("role").getValue(String.class);
                        UserRole role = UserRole.AGENT_CAISSE;
                        if (roleRaw != null) {
                            try {
                                role = UserRole.valueOf(roleRaw);
                            } catch (IllegalArgumentException ignored) {

                            }
                        }
                        UserEntity entity = new UserEntity(firebaseUser.getUid(),
                                name != null ? name : firebaseUser.getEmail(),
                                firebaseUser.getEmail(), role, false, System.currentTimeMillis());
                        persistAndComplete(entity, callback);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                        UserEntity entity = new UserEntity(firebaseUser.getUid(), firebaseUser.getEmail(),
                                firebaseUser.getEmail(), UserRole.AGENT_CAISSE, false, System.currentTimeMillis());
                        persistAndComplete(entity, callback);
                    }
                });
    }

    private void persistAndComplete(UserEntity entity, AuthResultCallback callback) {
        executors.diskIO().execute(() -> {
            userDao.insert(entity);
            sessionManager.saveUserSession(entity.getUid(), entity.getName(), entity.getEmail(), entity.getRole());
            executors.mainThread(() -> callback.onSuccess(entity));
        });
    }

    public void logout() {
        firebaseAuthManager.logout();
        sessionManager.clearSession();
    }
}
