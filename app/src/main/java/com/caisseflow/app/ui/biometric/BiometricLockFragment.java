package com.caisseflow.app.ui.biometric;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.caisseflow.app.CaisseFlowApp;
import com.caisseflow.app.R;
import com.caisseflow.app.data.repository.AuthRepository;
import com.caisseflow.app.databinding.FragmentBiometricLockBinding;
import com.caisseflow.app.util.BiometricHelper;
import com.google.android.material.snackbar.Snackbar;

public class BiometricLockFragment extends Fragment {

    private FragmentBiometricLockBinding binding;
    private AuthRepository authRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBiometricLockBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authRepository = ((CaisseFlowApp) requireActivity().getApplication()).getAppContainer().authRepository;

        binding.unlockButton.setOnClickListener(v -> promptBiometric());
        binding.usePasswordButton.setOnClickListener(v -> fallbackToLogin());

        if (BiometricHelper.isBiometricAvailable(requireContext())) {
            promptBiometric();
        } else {
            Snackbar.make(binding.getRoot(), getString(R.string.biometric_not_available), Snackbar.LENGTH_LONG).show();
        }
    }

    private void promptBiometric() {
        BiometricHelper.authenticate(this, new BiometricHelper.Callback() {
            @Override
            public void onSuccess() {
                if (isAdded()) {
                    NavHostFragment.findNavController(BiometricLockFragment.this)
                            .navigate(R.id.action_biometric_to_dashboard);
                }
            }

            @Override
            public void onError(String message) {
                if (isAdded() && binding != null) {
                    Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFallbackToPassword() {
                fallbackToLogin();
            }
        });
    }

    private void fallbackToLogin() {
        authRepository.logout();
        if (isAdded()) {
            NavHostFragment.findNavController(this).navigate(R.id.action_biometric_to_login);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
