package com.caisseflow.app.ui.users;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.caisseflow.app.R;
import com.caisseflow.app.data.remote.firebase.RemoteUserSummary;
import com.caisseflow.app.databinding.FragmentUserManagementBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.ui.users.adapter.UserManagementAdapter;
import com.caisseflow.app.util.Result;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class UserManagementFragment extends Fragment {

    private FragmentUserManagementBinding binding;
    private UserManagementViewModel viewModel;
    private UserManagementAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentUserManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(UserManagementViewModel.class);

        if (!viewModel.canManageUsers()) {
            Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        adapter = new UserManagementAdapter(this::onChangeRoleClick, viewModel.getCurrentUid());
        binding.usersRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.usersRecyclerView.setAdapter(adapter);
        binding.emptyState.emptyStateText.setText(R.string.user_management_empty);

        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadUsers());

        viewModel.observeUsers().observe(getViewLifecycleOwner(), this::renderUsers);
        viewModel.observeLoading().observe(getViewLifecycleOwner(), loading -> {
            binding.loadingProgress.setVisibility(loading != null && loading ? View.VISIBLE : View.GONE);
            binding.swipeRefresh.setRefreshing(false);
        });
        viewModel.getUpdateResult().observe(getViewLifecycleOwner(), this::onUpdateResult);
    }

    private void renderUsers(List<RemoteUserSummary> users) {
        if (binding == null) {
            return;
        }
        adapter.submitList(users);
        boolean isEmpty = users == null || users.isEmpty();
        binding.emptyState.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.usersRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void onChangeRoleClick(RemoteUserSummary user) {
        UserRole[] roles = UserRole.values();
        String[] labels = new String[roles.length];
        int currentIndex = 0;
        for (int i = 0; i < roles.length; i++) {
            labels[i] = getString(roles[i].getLabelResId());
            if (roles[i] == user.getRole()) {
                currentIndex = i;
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.user_management_change_role_title, user.getName()))
                .setSingleChoiceItems(labels, currentIndex, (dialog, which) -> {
                    viewModel.updateRole(user.getUid(), roles[which]);
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void onUpdateResult(Result<Void> result) {
        if (binding == null || result == null || result.isLoading()) {
            return;
        }
        if (result.isSuccess()) {
            Snackbar.make(binding.getRoot(), R.string.user_management_role_updated, Snackbar.LENGTH_SHORT).show();
        } else if (result.isError()) {
            Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
