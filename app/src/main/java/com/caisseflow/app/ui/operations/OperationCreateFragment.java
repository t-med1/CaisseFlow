package com.caisseflow.app.ui.operations;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.caisseflow.app.R;
import com.caisseflow.app.data.local.entity.CurrencyEntity;
import com.caisseflow.app.databinding.FragmentOperationCreateBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.domain.model.OperationType;
import com.caisseflow.app.ui.common.AnimationUtils;
import com.caisseflow.app.util.CurrencyFormatter;
import com.caisseflow.app.util.Result;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OperationCreateFragment extends Fragment {

    private FragmentOperationCreateBinding binding;
    private OperationCreateViewModel viewModel;

    private List<CurrencyEntity> currencies = new ArrayList<>();
    private OperationType selectedType;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOperationCreateBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(OperationCreateViewModel.class);

        if (!viewModel.canCreateOperation()) {
            Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        setupTypeDropdown();
        setupAmountAndRateWatchers();

        viewModel.observeCurrencies().observe(getViewLifecycleOwner(), this::onCurrenciesLoaded);
        viewModel.getSuggestedRate().observe(getViewLifecycleOwner(), this::onSuggestedRate);
        viewModel.getSubmitResult().observe(getViewLifecycleOwner(), this::onSubmitResult);

        binding.saveOperationButton.setOnClickListener(v -> attemptSubmit());
    }

    private void setupTypeDropdown() {
        OperationType[] types = OperationType.values();
        String[] labels = new String[types.length];
        for (int i = 0; i < types.length; i++) {
            labels[i] = getString(types[i].getLabelResId());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, labels);
        binding.typeDropdown.setAdapter(adapter);
        binding.typeDropdown.setOnItemClickListener((parent, v, position, id) -> {
            selectedType = types[position];
            updateFieldsVisibility();
        });
    }

    private void updateFieldsVisibility() {
        boolean needsTarget = selectedType == OperationType.CHANGE || selectedType == OperationType.TRANSFERT_RECEPTION;
        binding.targetCurrencyLayout.setVisibility(needsTarget ? View.VISIBLE : View.GONE);
        binding.rateLayout.setVisibility(needsTarget ? View.VISIBLE : View.GONE);
        binding.convertedAmountPreview.setVisibility(needsTarget ? View.VISIBLE : View.GONE);
        updateConvertedPreview();
    }

    private void onCurrenciesLoaded(List<CurrencyEntity> loaded) {
        currencies = loaded != null ? loaded : new ArrayList<>();
        List<String> codes = new ArrayList<>();
        for (CurrencyEntity currency : currencies) {
            codes.add(currency.getCode());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, codes);
        binding.sourceCurrencyDropdown.setAdapter(adapter);
        binding.targetCurrencyDropdown.setAdapter(adapter);

        binding.sourceCurrencyDropdown.setOnItemClickListener((parent, v, position, id) -> onCurrencyPairChanged());
        binding.targetCurrencyDropdown.setOnItemClickListener((parent, v, position, id) -> onCurrencyPairChanged());
    }

    private void onCurrencyPairChanged() {
        String source = textOf(binding.sourceCurrencyDropdown);
        String target = textOf(binding.targetCurrencyDropdown);
        viewModel.lookupRate(source, target);
    }

    private void onSuggestedRate(BigDecimal rate) {
        if (rate != null) {
            binding.rateInput.setText(rate.toPlainString());
        }
    }

    private void setupAmountAndRateWatchers() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateConvertedPreview();
            }
        };
        binding.amountInput.addTextChangedListener(watcher);
        binding.rateInput.addTextChangedListener(watcher);
    }

    private void updateConvertedPreview() {
        BigDecimal amount = CurrencyFormatter.parseInput(textOf(binding.amountInput));
        BigDecimal rate = CurrencyFormatter.parseInput(textOf(binding.rateInput));
        if (amount != null && rate != null) {
            BigDecimal converted = viewModel.convert(amount, rate);
            String targetCurrency = textOf(binding.targetCurrencyDropdown);
            binding.convertedAmountPreview.setText(
                    getString(R.string.label_converted_amount) + " : " + CurrencyFormatter.format(converted, targetCurrency));
        }
    }

    private void attemptSubmit() {
        clearErrors();
        BigDecimal amount = CurrencyFormatter.parseInput(textOf(binding.amountInput));
        BigDecimal rate = CurrencyFormatter.parseInput(textOf(binding.rateInput));
        BigDecimal commission = CurrencyFormatter.parseInput(textOf(binding.commissionInput));
        String sourceCurrency = textOf(binding.sourceCurrencyDropdown);
        String targetCurrency = textOf(binding.targetCurrencyDropdown);
        String clientName = textOf(binding.clientNameInput);
        String clientPhone = textOf(binding.clientPhoneInput);
        String notes = textOf(binding.notesInput);

        viewModel.submit(selectedType, amount, sourceCurrency, targetCurrency, rate, commission,
                clientName, clientPhone, notes);
    }

    private void onSubmitResult(Result<?> result) {
        binding.saveProgress.setVisibility(result.isLoading() ? View.VISIBLE : View.GONE);
        binding.saveOperationButton.setEnabled(!result.isLoading());

        if (result.isSuccess()) {
            Snackbar.make(binding.getRoot(), R.string.operation_saved_success, Snackbar.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).popBackStack();
        } else if (result.isError()) {
            showError(result.getMessage());
        }
    }

    private void clearErrors() {
        binding.amountLayout.setError(null);
        binding.sourceCurrencyLayout.setError(null);
        binding.targetCurrencyLayout.setError(null);
        binding.clientNameLayout.setError(null);
    }

    private void showError(String code) {
        switch (code == null ? "" : code) {
            case "TYPE_REQUIRED":
                Snackbar.make(binding.getRoot(), R.string.operation_type, Snackbar.LENGTH_LONG).show();
                AnimationUtils.shake(binding.typeLayout);
                break;
            case "AMOUNT_INVALID":
                binding.amountLayout.setError(getString(R.string.error_amount_invalid));
                AnimationUtils.shake(binding.amountLayout);
                break;
            case "CURRENCY_REQUIRED":
                binding.sourceCurrencyLayout.setError(getString(R.string.error_currency_required));
                AnimationUtils.shake(binding.sourceCurrencyLayout);
                break;
            case "TARGET_CURRENCY_INVALID":
                binding.targetCurrencyLayout.setError(getString(R.string.error_same_currency));
                AnimationUtils.shake(binding.targetCurrencyLayout);
                break;
            case "CLIENT_REQUIRED":
                binding.clientNameLayout.setError(getString(R.string.error_client_required));
                AnimationUtils.shake(binding.clientNameLayout);
                break;
            case "INSUFFICIENT_BALANCE":
                Snackbar.make(binding.getRoot(), R.string.error_insufficient_balance, Snackbar.LENGTH_LONG).show();
                AnimationUtils.shake(binding.amountLayout);
                break;
            default:
                Snackbar.make(binding.getRoot(), code, Snackbar.LENGTH_LONG).show();
        }
    }

    private String textOf(TextInputEditText input) {
        return input.getText() != null ? input.getText().toString() : "";
    }

    private String textOf(android.widget.AutoCompleteTextView input) {
        return input.getText() != null ? input.getText().toString() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
