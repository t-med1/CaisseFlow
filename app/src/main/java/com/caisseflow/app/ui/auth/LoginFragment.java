package com.caisseflow.app.ui.auth;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.caisseflow.app.R;
import com.caisseflow.app.databinding.FragmentLoginBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.ui.common.AnimationUtils;
import com.caisseflow.app.util.InputValidator;
import com.caisseflow.app.util.Result;
import com.google.android.material.snackbar.Snackbar;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(AuthViewModel.class);

        binding.loginButton.setOnClickListener(v -> attemptLogin());
        binding.registerLinkButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_login_to_register));

        setupRealtimeValidation();

        viewModel.getAuthResult().observe(getViewLifecycleOwner(), this::onAuthResult);
    }

    private void setupRealtimeValidation() {
        binding.emailInput.addTextChangedListener(new SimpleTextWatcher(() -> {
            String email = textOf(binding.emailInput);
            binding.emailLayout.setError(
                    email.isEmpty() || InputValidator.isValidEmail(email) ? null : getString(R.string.error_email_invalid));
            updateLoginButtonState();
        }));
        binding.passwordInput.addTextChangedListener(new SimpleTextWatcher(() -> {
            String password = textOf(binding.passwordInput);
            binding.passwordLayout.setError(
                    password.isEmpty() || InputValidator.isValidPassword(password)
                            ? null : getString(R.string.error_password_too_short));
            updateLoginButtonState();
        }));
        updateLoginButtonState();
    }

    private void updateLoginButtonState() {
        boolean valid = InputValidator.isValidEmail(textOf(binding.emailInput))
                && InputValidator.isValidPassword(textOf(binding.passwordInput));
        binding.loginButton.setEnabled(valid);
    }

    private void attemptLogin() {
        String email = textOf(binding.emailInput);
        String password = textOf(binding.passwordInput);
        binding.emailLayout.setError(null);
        binding.passwordLayout.setError(null);
        viewModel.login(email, password);
    }

    private void onAuthResult(Result<?> result) {
        binding.loginProgress.setVisibility(result.isLoading() ? View.VISIBLE : View.GONE);
        binding.loginButton.setEnabled(!result.isLoading());

        if (result.isSuccess()) {
            NavHostFragment.findNavController(this).navigate(R.id.action_login_to_dashboard);
        } else if (result.isError()) {
            showError(result.getMessage());
        }
    }

    private void showError(String code) {
        switch (code == null ? "" : code) {
            case "EMAIL_INVALID":
                binding.emailLayout.setError(getString(R.string.error_email_invalid));
                AnimationUtils.shake(binding.emailLayout);
                break;
            case "PASSWORD_TOO_SHORT":
                binding.passwordLayout.setError(getString(R.string.error_password_too_short));
                AnimationUtils.shake(binding.passwordLayout);
                break;
            default:
                Snackbar.make(binding.getRoot(), getString(R.string.error_auth_failed, code), Snackbar.LENGTH_LONG).show();
                AnimationUtils.shake(binding.loginButton);
        }
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText input) {
        return input.getText() != null ? input.getText().toString() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static final class SimpleTextWatcher implements TextWatcher {
        interface Callback {
            void onChanged();
        }

        private final Callback callback;

        SimpleTextWatcher(Callback callback) {
            this.callback = callback;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            callback.onChanged();
        }
    }
}
