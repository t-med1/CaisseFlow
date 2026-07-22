package com.caisseflow.app.data.repository;

import androidx.annotation.NonNull;

import com.caisseflow.app.data.remote.firebase.RemoteUserSummary;
import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.util.Constants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class UserDirectoryRepository {

    public interface UsersCallback {
        void onResult(List<RemoteUserSummary> users);

        void onError(String message);
    }

    public interface SimpleCallback {
        void onSuccess();

        void onError(String message);
    }

    private final DatabaseReference usersRef;

    public UserDirectoryRepository() {
        this.usersRef = FirebaseDatabase.getInstance(Constants.FIREBASE_DATABASE_URL)
                .getReference(Constants.FB_NODE_USERS);
    }

    public void loadUsers(UsersCallback callback) {
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<RemoteUserSummary> users = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    String uid = child.getKey();
                    String name = child.child("name").getValue(String.class);
                    String email = child.child("email").getValue(String.class);
                    String roleRaw = child.child("role").getValue(String.class);
                    users.add(new RemoteUserSummary(uid, name, email, parseRole(roleRaw)));
                }
                callback.onResult(users);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public void updateUserRole(String uid, UserRole role, SimpleCallback callback) {
        usersRef.child(uid).child("role").setValue(role.name())
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Erreur inconnue"));
    }

    private UserRole parseRole(String raw) {
        if (raw == null) {
            return UserRole.AGENT_CAISSE;
        }
        try {
            return UserRole.valueOf(raw);
        } catch (IllegalArgumentException e) {
            return UserRole.AGENT_CAISSE;
        }
    }
}
