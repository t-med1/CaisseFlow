package com.caisseflow.app.ui.currency;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.caisseflow.app.R;
import com.caisseflow.app.databinding.FragmentCurrencyListBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.ui.currency.adapter.CurrencyRateAdapter;
import com.caisseflow.app.util.Result;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class CurrencyListFragment extends Fragment implements MenuProvider {

    private FragmentCurrencyListBinding binding;
    private CurrencyListViewModel viewModel;
    private CurrencyRateAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCurrencyListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(CurrencyListViewModel.class);
        requireActivity().addMenuProvider(this, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        adapter = new CurrencyRateAdapter();
        binding.currenciesRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.currenciesRecyclerView.setAdapter(adapter);
        binding.emptyState.emptyStateText.setText(R.string.empty_state_default);

        binding.addCurrencyFab.setVisibility(viewModel.canManageCurrencies() ? View.VISIBLE : View.GONE);
        binding.addCurrencyFab.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_currencyList_to_currencyAdd));

        viewModel.observeCurrencyItems().observe(getViewLifecycleOwner(), this::renderList);
        viewModel.getRefreshResult().observe(getViewLifecycleOwner(), this::onRefreshResult);
    }

    private void renderList(List<CurrencyRateItem> items) {
        adapter.submitList(items);
        boolean isEmpty = items == null || items.isEmpty();
        binding.emptyState.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.currenciesRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void onRefreshResult(Result<Void> result) {
        binding.refreshProgress.setVisibility(result.isLoading() ? View.VISIBLE : View.GONE);
        if (result.isError()) {
            String messageResKey = "OFFLINE".equals(result.getMessage())
                    ? getString(R.string.error_network) : result.getMessage();
            Snackbar.make(binding.getRoot(), messageResKey, Snackbar.LENGTH_LONG).show();
        }
    }

    @Override
    public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.menu_currency_list, menu);
    }

    @Override
    public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_refresh_rates) {
            viewModel.refreshRates(requireContext());
            return true;
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
