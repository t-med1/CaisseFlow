package com.caisseflow.app.data.remote.firebase;

import androidx.annotation.NonNull;

import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.util.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class FirebaseAuthManager {

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);

        void onError(String message);
    }

    private final FirebaseAuth firebaseAuth;

    public FirebaseAuthManager() {
        this.firebaseAuth = FirebaseAuth.getInstance();
    }

    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return firebaseAuth.getCurrentUser() != null;
    }

    public void login(String email, String password, AuthCallback callback) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && firebaseAuth.getCurrentUser() != null) {
                        callback.onSuccess(firebaseAuth.getCurrentUser());
                    } else {
                        callback.onError(describeError(task.getException()));
                    }
                });
    }

    public void register(String name, String email, String password, UserRole role, AuthCallback callback) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && firebaseAuth.getCurrentUser() != null) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        writeUserProfile(user.getUid(), name, email, role);
                        callback.onSuccess(user);
                    } else {
                        callback.onError(describeError(task.getException()));
                    }
                });
    }

    private void writeUserProfile(String uid, String name, String email, UserRole role) {
        DatabaseReference ref = FirebaseDatabase.getInstance(Constants.FIREBASE_DATABASE_URL)
                .getReference(Constants.FB_NODE_USERS)
                .child(uid);
        Map<String, Object> profile = new HashMap<>();
        profile.put("name", name);
        profile.put("email", email);
        profile.put("role", role.name());
        profile.put("createdAt", System.currentTimeMillis());
        ref.setValue(profile);
    }

    public void logout() {
        firebaseAuth.signOut();
    }

    @NonNull
    private String describeError(Exception exception) {
        return exception != null && exception.getMessage() != null
                ? exception.getMessage()
                : "Erreur inconnue";
    }
}
