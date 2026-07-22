package com.caisseflow.app.ui.currency;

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
import com.caisseflow.app.databinding.FragmentCurrencyAddBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.util.InputValidator;
import com.google.android.material.snackbar.Snackbar;

public class CurrencyAddFragment extends Fragment {

    private FragmentCurrencyAddBinding binding;
    private CurrencyAddViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCurrencyAddBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(CurrencyAddViewModel.class);

        if (!viewModel.canManageCurrencies()) {
            Snackbar.make(binding.getRoot(), R.string.error_generic, Snackbar.LENGTH_LONG).show();
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        binding.saveCurrencyButton.setOnClickListener(v -> attemptSave());
    }

    private void attemptSave() {
        binding.codeLayout.setError(null);
        binding.nameLayout.setError(null);

        String code = textOf(binding.codeInput);
        String name = textOf(binding.nameInput);
        String symbol = textOf(binding.symbolInput);

        if (code.length() != 3) {
            binding.codeLayout.setError(getString(R.string.currency_code));
            return;
        }
        if (!InputValidator.isNotBlank(name)) {
            binding.nameLayout.setError(getString(R.string.error_name_required));
            return;
        }

        viewModel.addCurrency(code, name, symbol);
        NavHostFragment.findNavController(this).popBackStack();
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText input) {
        return input.getText() != null ? input.getText().toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
