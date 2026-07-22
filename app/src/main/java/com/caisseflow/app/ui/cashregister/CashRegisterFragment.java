package com.caisseflow.app.ui.cashregister;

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
import com.caisseflow.app.data.local.entity.CashBalanceEntity;
import com.caisseflow.app.databinding.FragmentCashRegisterBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.ui.cashregister.adapter.CashBalanceAdapter;

import java.util.List;

public class CashRegisterFragment extends Fragment {

    private FragmentCashRegisterBinding binding;
    private CashRegisterViewModel viewModel;
    private CashBalanceAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCashRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(CashRegisterViewModel.class);

        adapter = new CashBalanceAdapter(this::onCloseClick);
        adapter.setCanClose(viewModel.canCreateClosure());
        binding.balancesRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.balancesRecyclerView.setAdapter(adapter);
        binding.emptyState.emptyStateText.setText(R.string.empty_state_default);

        binding.viewHistoryButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_cashRegister_to_closureHistory));

        viewModel.observeBalances().observe(getViewLifecycleOwner(), this::renderBalances);
    }

    private void renderBalances(List<CashBalanceEntity> balances) {
        adapter.submitList(balances);
        boolean isEmpty = balances == null || balances.isEmpty();
        binding.emptyState.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.balancesRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void onCloseClick(CashBalanceEntity balance) {
        Bundle args = new Bundle();
        args.putString("currencyCode", balance.getCurrencyCode());
        NavHostFragment.findNavController(this).navigate(R.id.action_cashRegister_to_closureCreate, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
