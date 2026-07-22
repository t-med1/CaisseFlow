package com.caisseflow.app.ui.users;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.remote.firebase.RemoteUserSummary;
import com.caisseflow.app.data.repository.UserDirectoryRepository;
import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.util.Result;

import java.util.List;

public class UserManagementViewModel extends ViewModel {

    private final UserDirectoryRepository userDirectoryRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<List<RemoteUserSummary>> users = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Result<Void>> updateResult = new MutableLiveData<>();

    public UserManagementViewModel(UserDirectoryRepository userDirectoryRepository, SessionManager sessionManager) {
        this.userDirectoryRepository = userDirectoryRepository;
        this.sessionManager = sessionManager;
        loadUsers();
    }

    public boolean canManageUsers() {
        UserRole role = sessionManager.getUserRole();
        return role != null && role.canManageSettings();
    }

    public String getCurrentUid() {
        return sessionManager.getUserUid();
    }

    public LiveData<List<RemoteUserSummary>> observeUsers() {
        return users;
    }

    public LiveData<Boolean> observeLoading() {
        return loading;
    }

    public LiveData<Result<Void>> getUpdateResult() {
        return updateResult;
    }

    public void loadUsers() {
        loading.setValue(true);
        userDirectoryRepository.loadUsers(new UserDirectoryRepository.UsersCallback() {
            @Override
            public void onResult(List<RemoteUserSummary> result) {
                loading.postValue(false);
                users.postValue(result);
            }

            @Override
            public void onError(String message) {
                loading.postValue(false);
                updateResult.postValue(Result.error(message));
            }
        });
    }

    public void updateRole(String uid, UserRole role) {
        userDirectoryRepository.updateUserRole(uid, role, new UserDirectoryRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                updateResult.postValue(Result.success(null));
                loadUsers();
            }

            @Override
            public void onError(String message) {
                updateResult.postValue(Result.error(message));
            }
        });
    }
}
