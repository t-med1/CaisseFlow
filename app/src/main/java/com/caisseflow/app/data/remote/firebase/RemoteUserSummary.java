package com.caisseflow.app.data.remote.firebase;

import com.caisseflow.app.domain.model.UserRole;

public class RemoteUserSummary {

    private final String uid;
    private final String name;
    private final String email;
    private final UserRole role;

    public RemoteUserSummary(String uid, String name, String email, UserRole role) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getUid() {
        return uid;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }
}
