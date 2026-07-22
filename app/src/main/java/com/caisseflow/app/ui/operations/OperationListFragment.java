package com.caisseflow.app.ui.operations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.caisseflow.app.R;
import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.databinding.FragmentOperationListBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.ui.operations.adapter.OperationAdapter;

import java.util.List;

public class OperationListFragment extends Fragment implements MenuProvider {

    private FragmentOperationListBinding binding;
    private OperationListViewModel viewModel;
    private OperationAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOperationListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(OperationListViewModel.class);

        requireActivity().addMenuProvider(this, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        adapter = new OperationAdapter(this::onOperationClick);
        binding.operationsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.operationsRecyclerView.setAdapter(adapter);

        binding.newOperationButton.setVisibility(viewModel.canCreateOperation() ? View.VISIBLE : View.GONE);
        binding.newOperationButton.setOnClickListener(v -> navigateToCreate());
        binding.emptyState.emptyStateActionButton.setText(R.string.operation_empty_action);
        binding.emptyState.emptyStateActionButton.setOnClickListener(v -> navigateToCreate());

        binding.typeFilterChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            viewModel.setTypeFilter(typeFilterFor(id));
        });

        binding.shimmerContainer.getRoot().startShimmer();
        viewModel.getFilteredOperations().observe(getViewLifecycleOwner(), this::renderList);
    }

    private void navigateToCreate() {
        NavHostFragment.findNavController(this).navigate(R.id.action_operationList_to_operationCreate);
    }

    private String typeFilterFor(int chipId) {
        if (chipId == R.id.chipDepot) return "DEPOT";
        if (chipId == R.id.chipRetrait) return "RETRAIT";
        if (chipId == R.id.chipChange) return "CHANGE";
        if (chipId == R.id.chipEnvoi) return "TRANSFERT_ENVOI";
        if (chipId == R.id.chipReception) return "TRANSFERT_RECEPTION";
        return "ALL";
    }

    private void renderList(List<OperationEntity> operations) {
        adapter.submitList(operations);

        binding.shimmerContainer.getRoot().stopShimmer();
        binding.shimmerContainer.getRoot().setVisibility(View.GONE);

        boolean isEmpty = operations == null || operations.isEmpty();
        binding.emptyState.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.operationsRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

        boolean canCreate = viewModel.canCreateOperation();
        binding.emptyState.emptyStateText.setText(R.string.operation_empty_list);
        binding.emptyState.emptyStateActionButton.setVisibility(canCreate ? View.VISIBLE : View.GONE);
    }

    private void onOperationClick(OperationEntity operation) {
        Bundle args = new Bundle();
        args.putString("operationId", operation.getId());
        NavHostFragment.findNavController(this).navigate(R.id.action_operationList_to_operationDetail, args);
    }

    @Override
    public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.menu_operation_list, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint(getString(R.string.operation_search_hint));
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    viewModel.setQuery(query);
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    viewModel.setQuery(newText);
                    return true;
                }
            });
        }
    }

    @Override
    public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
        return false;
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            binding.shimmerContainer.getRoot().stopShimmer();
        }
        super.onDestroyView();
        binding = null;
    }
}
