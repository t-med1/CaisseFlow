package com.caisseflow.app.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.UserEntity;
import com.caisseflow.app.data.repository.AuthRepository;
import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.util.InputValidator;
import com.caisseflow.app.util.Result;

public class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final MutableLiveData<Result<UserEntity>> authResult = new MutableLiveData<>();

    public AuthViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public LiveData<Result<UserEntity>> getAuthResult() {
        return authResult;
    }

    public void login(String email, String password) {
        String validationError = validateLogin(email, password);
        if (validationError != null) {
            authResult.setValue(Result.error(validationError));
            return;
        }
        authResult.setValue(Result.loading());
        authRepository.login(email.trim(), password, new AuthRepository.AuthResultCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                authResult.setValue(Result.success(user));
            }

            @Override
            public void onError(String message) {
                authResult.setValue(Result.error(message));
            }
        });
    }

    public void register(String name, String email, String password, String confirmPassword, UserRole role) {
        String validationError = validateRegister(name, email, password, confirmPassword);
        if (validationError != null) {
            authResult.setValue(Result.error(validationError));
            return;
        }
        authResult.setValue(Result.loading());
        authRepository.register(name.trim(), email.trim(), password, role, new AuthRepository.AuthResultCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                authResult.setValue(Result.success(user));
            }

            @Override
            public void onError(String message) {
                authResult.setValue(Result.error(message));
            }
        });
    }

    private String validateLogin(String email, String password) {
        if (!InputValidator.isValidEmail(email)) {
            return "EMAIL_INVALID";
        }
        if (!InputValidator.isValidPassword(password)) {
            return "PASSWORD_TOO_SHORT";
        }
        return null;
    }

    private String validateRegister(String name, String email, String password, String confirmPassword) {
        if (!InputValidator.isNotBlank(name)) {
            return "NAME_REQUIRED";
        }
        if (!InputValidator.isValidEmail(email)) {
            return "EMAIL_INVALID";
        }
        if (!InputValidator.isValidPassword(password)) {
            return "PASSWORD_TOO_SHORT";
        }
        if (!password.equals(confirmPassword)) {
            return "PASSWORD_MISMATCH";
        }
        return null;
    }
}
