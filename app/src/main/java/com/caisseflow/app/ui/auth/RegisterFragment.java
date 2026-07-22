package com.caisseflow.app.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.caisseflow.app.R;
import com.caisseflow.app.databinding.FragmentRegisterBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.ui.common.AnimationUtils;
import com.caisseflow.app.util.Result;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(AuthViewModel.class);

        binding.registerButton.setOnClickListener(v -> attemptRegister());
        viewModel.getAuthResult().observe(getViewLifecycleOwner(), this::onAuthResult);
    }

    private void attemptRegister() {
        binding.nameLayout.setError(null);
        binding.emailLayout.setError(null);
        binding.passwordLayout.setError(null);
        binding.confirmPasswordLayout.setError(null);

        viewModel.register(textOf(binding.nameInput), textOf(binding.emailInput),
                textOf(binding.passwordInput), textOf(binding.confirmPasswordInput), UserRole.AGENT_CAISSE);
    }

    private void onAuthResult(Result<?> result) {
        binding.registerProgress.setVisibility(result.isLoading() ? View.VISIBLE : View.GONE);
        binding.registerButton.setEnabled(!result.isLoading());

        if (result.isSuccess()) {
            NavHostFragment.findNavController(this).navigate(R.id.action_register_to_dashboard);
        } else if (result.isError()) {
            showError(result.getMessage());
        }
    }

    private void showError(String code) {
        switch (code == null ? "" : code) {
            case "NAME_REQUIRED":
                binding.nameLayout.setError(getString(R.string.error_name_required));
                AnimationUtils.shake(binding.nameLayout);
                break;
            case "EMAIL_INVALID":
                binding.emailLayout.setError(getString(R.string.error_email_invalid));
                AnimationUtils.shake(binding.emailLayout);
                break;
            case "PASSWORD_TOO_SHORT":
                binding.passwordLayout.setError(getString(R.string.error_password_too_short));
                AnimationUtils.shake(binding.passwordLayout);
                break;
            case "PASSWORD_MISMATCH":
                binding.confirmPasswordLayout.setError(getString(R.string.error_password_mismatch));
                AnimationUtils.shake(binding.confirmPasswordLayout);
                break;
            default:
                Snackbar.make(binding.getRoot(), getString(R.string.error_auth_failed, code), Snackbar.LENGTH_LONG)
                        .show();
                AnimationUtils.shake(binding.registerButton);
        }
    }

    private String textOf(TextInputEditText input) {
        return input.getText() != null ? input.getText().toString() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
