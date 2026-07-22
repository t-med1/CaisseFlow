package com.caisseflow.app.ui.cashregister;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.caisseflow.app.R;
import com.caisseflow.app.data.local.entity.CashBalanceEntity;
import com.caisseflow.app.databinding.FragmentCashClosureCreateBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.ui.common.AnimationUtils;
import com.caisseflow.app.util.CurrencyFormatter;
import com.caisseflow.app.util.Result;
import com.google.android.material.snackbar.Snackbar;

import java.math.BigDecimal;

public class CashClosureCreateFragment extends Fragment {

    private FragmentCashClosureCreateBinding binding;
    private CashClosureCreateViewModel viewModel;
    private String currencyCode;
    private BigDecimal theoreticalAmount = BigDecimal.ZERO;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCashClosureCreateBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(CashClosureCreateViewModel.class);

        if (!viewModel.canCreateClosure()) {
            Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
            androidx.navigation.fragment.NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        currencyCode = requireArguments().getString("currencyCode");
        binding.currencyTitle.setText(getString(R.string.cash_closure_title) + " — " + currencyCode);

        viewModel.observeBalance(currencyCode).observe(getViewLifecycleOwner(), this::onBalanceLoaded);
        viewModel.getResult().observe(getViewLifecycleOwner(), this::onResult);

        binding.confirmClosureButton.setOnClickListener(v -> attemptSubmit());
    }

    private void onBalanceLoaded(CashBalanceEntity balance) {
        theoreticalAmount = balance != null && balance.getAmount() != null ? balance.getAmount() : BigDecimal.ZERO;
        binding.theoreticalAmountText.setText(CurrencyFormatter.format(theoreticalAmount, currencyCode));
    }

    private void attemptSubmit() {
        binding.realAmountLayout.setError(null);
        BigDecimal realAmount = CurrencyFormatter.parseInput(
                binding.realAmountInput.getText() != null ? binding.realAmountInput.getText().toString() : "");
        if (realAmount == null) {
            binding.realAmountLayout.setError(getString(R.string.error_amount_invalid));
            AnimationUtils.shake(binding.realAmountLayout);
            return;
        }
        String notes = binding.notesInput.getText() != null ? binding.notesInput.getText().toString() : "";
        viewModel.submit(currencyCode, realAmount, notes);
    }

    private void onResult(Result<CashClosureCreateViewModel.ClosureOutcome> result) {
        binding.closureProgress.setVisibility(result.isLoading() ? View.VISIBLE : View.GONE);
        binding.confirmClosureButton.setEnabled(!result.isLoading());

        if (result.isSuccess() && result.getData() != null) {
            CashClosureCreateViewModel.ClosureOutcome outcome = result.getData();
            binding.discrepancyText.setAlpha(0f);
            binding.discrepancyText.setVisibility(View.VISIBLE);
            binding.discrepancyText.animate().alpha(1f).setDuration(300).start();
            if (outcome.hasDiscrepancy) {
                binding.discrepancyText.setText(getString(R.string.cash_closure_difference_detected,
                        CurrencyFormatter.formatSigned(outcome.closure.getDifference(), currencyCode)));
                binding.discrepancyText.setBackgroundResource(R.drawable.bg_badge_danger);
            } else {
                binding.discrepancyText.setText(R.string.cash_closure_no_difference);
                binding.discrepancyText.setBackgroundResource(R.drawable.bg_badge_success);
            }
            Snackbar.make(binding.getRoot(), R.string.cash_closure_success, Snackbar.LENGTH_LONG).show();
            binding.confirmClosureButton.setEnabled(false);
        } else if (result.isError()) {
            Snackbar.make(binding.getRoot(), result.getMessage(), Snackbar.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
