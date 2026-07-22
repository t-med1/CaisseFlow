package com.caisseflow.app.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.caisseflow.app.R;
import com.caisseflow.app.databinding.FragmentSettingsBinding;
import com.caisseflow.app.databinding.RowPermissionBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.sync.SyncScheduler;
import com.caisseflow.app.util.BiometricHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.LinkedHashMap;
import java.util.Map;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SettingsViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(SettingsViewModel.class);

        viewModel.observeCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                binding.userNameText.setText(user.getName());
                String roleLabel = getString(user.getRole().getLabelResId());
                binding.userEmailText.setText(user.getEmail() + " · " + roleLabel);
                renderPermissions(user.getRole());
                binding.adminSection.setVisibility(user.getRole().canManageSettings() ? View.VISIBLE : View.GONE);
            }
        });

        setupBiometricSwitch();
        setupThemeSelector();

        binding.syncNowButton.setOnClickListener(v -> {
            SyncScheduler.enqueueImmediateSync(requireContext());
            Snackbar.make(binding.getRoot(), R.string.settings_sync_now, Snackbar.LENGTH_SHORT).show();
        });

        binding.manageUsersButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_settings_to_userManagement));

        binding.logoutButton.setOnClickListener(v -> confirmLogout());
    }

    private void renderPermissions(UserRole role) {
        binding.permissionsContainer.removeAllViews();

        Map<Integer, Boolean> permissions = new LinkedHashMap<>();
        permissions.put(R.string.permissions_create_operation, role.canCreateOperation());
        permissions.put(R.string.permissions_validate_operation, role.canValidateOperation());
        permissions.put(R.string.permissions_manage_settings, role.canManageSettings());
        permissions.put(R.string.permissions_view_financial_data, role.canViewFinancialData());
        permissions.put(R.string.permissions_read_only, role.isReadOnly());

        for (Map.Entry<Integer, Boolean> entry : permissions.entrySet()) {
            RowPermissionBinding row = RowPermissionBinding.inflate(
                    getLayoutInflater(), binding.permissionsContainer, false);
            row.permissionLabel.setText(entry.getKey());
            boolean granted = entry.getValue();
            row.permissionIcon.setImageResource(granted ? R.drawable.ic_check_circle : R.drawable.ic_close);
            row.permissionIcon.setImageTintList(android.content.res.ColorStateList.valueOf(
                    getResources().getColor(granted ? R.color.cf_success : R.color.cf_neutral_gray,
                            requireContext().getTheme())));
            binding.permissionsContainer.addView(row.getRoot());
        }
    }

    private void setupBiometricSwitch() {
        boolean available = BiometricHelper.isBiometricAvailable(requireContext());
        binding.biometricSwitch.setEnabled(available);
        binding.biometricSwitch.setChecked(available && viewModel.isBiometricEnabled());
        if (!available) {
            binding.biometricSwitch.setText(R.string.biometric_not_available);
        }
        binding.biometricSwitch
                .setOnCheckedChangeListener((buttonView, isChecked) -> viewModel.setBiometricEnabled(isChecked));
    }

    private void setupThemeSelector() {
        int currentMode = viewModel.getThemeMode();
        if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            binding.themeDarkRadio.setChecked(true);
        } else if (currentMode == AppCompatDelegate.MODE_NIGHT_NO) {
            binding.themeLightRadio.setChecked(true);
        } else {
            binding.themeSystemRadio.setChecked(true);
        }

        binding.themeRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            int mode;
            if (checkedId == R.id.themeDarkRadio) {
                mode = AppCompatDelegate.MODE_NIGHT_YES;
            } else if (checkedId == R.id.themeLightRadio) {
                mode = AppCompatDelegate.MODE_NIGHT_NO;
            } else {
                mode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            }
            viewModel.setThemeMode(mode);
            AppCompatDelegate.setDefaultNightMode(mode);
        });
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setMessage(R.string.settings_logout_confirm)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_logout, (dialog, which) -> {
                    viewModel.logout();
                    NavHostFragment.findNavController(this).navigate(R.id.action_settings_to_login);
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
