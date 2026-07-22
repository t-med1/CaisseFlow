package com.caisseflow.app.ui.operations;

import android.content.Intent;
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

import com.caisseflow.app.R;
import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.databinding.FragmentOperationDetailBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.domain.model.OperationStatus;
import com.caisseflow.app.domain.model.SyncStatus;
import com.caisseflow.app.pdf.PdfReceiptGenerator;
import com.caisseflow.app.pdf.PdfShareHelper;
import com.caisseflow.app.util.AppExecutors;
import com.caisseflow.app.util.CurrencyFormatter;
import com.caisseflow.app.util.DateUtils;
import com.caisseflow.app.util.Result;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.IOException;

public class OperationDetailFragment extends Fragment implements MenuProvider {

    private FragmentOperationDetailBinding binding;
    private OperationDetailViewModel viewModel;
    private OperationEntity currentOperation;
    private MenuItem cancelMenuItem;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOperationDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(OperationDetailViewModel.class);
        requireActivity().addMenuProvider(this, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        binding.rowClient.labelText.setText(R.string.label_client_name);
        binding.rowPhone.labelText.setText(R.string.label_client_phone);
        binding.rowDate.labelText.setText(R.string.label_date);
        binding.rowRate.labelText.setText(R.string.label_exchange_rate);
        binding.rowCommission.labelText.setText(R.string.label_commission);
        binding.rowTargetCurrency.labelText.setText(R.string.label_target_currency);
        binding.rowAgent.labelText.setText(R.string.label_agent);
        binding.rowStatus.labelText.setText(R.string.label_status);
        binding.rowNotes.labelText.setText(R.string.label_notes);

        String operationId = requireArguments().getString("operationId");
        viewModel.observeOperation(operationId).observe(getViewLifecycleOwner(), this::render);
        viewModel.getCancelResult().observe(getViewLifecycleOwner(), this::onCancelResult);
    }

    private void render(OperationEntity operation) {
        if (operation == null || binding == null) {
            return;
        }
        currentOperation = operation;

        binding.typeText.setText(operation.getType() != null ? getString(operation.getType().getLabelResId()) : "-");
        binding.amountText.setText(CurrencyFormatter.format(operation.getAmount(), operation.getSourceCurrency()));

        if (operation.getSyncStatus() == SyncStatus.SYNCED) {
            binding.syncBadge.setText(R.string.sync_status_synced);
            binding.syncBadge.setBackgroundResource(R.drawable.bg_badge_success);
        } else if (operation.getSyncStatus() == SyncStatus.CONFLICT) {
            binding.syncBadge.setText(R.string.sync_status_conflict);
            binding.syncBadge.setBackgroundResource(R.drawable.bg_badge_danger);
        } else {
            binding.syncBadge.setText(R.string.sync_status_pending);
            binding.syncBadge.setBackgroundResource(R.drawable.bg_badge_warning);
        }

        binding.rowClient.valueText.setText(dashIfEmpty(operation.getClientName()));
        binding.rowPhone.valueText.setText(dashIfEmpty(operation.getClientPhone()));
        binding.rowDate.valueText.setText(DateUtils.formatDisplayDateTime(operation.getCreatedAt()));
        binding.rowRate.valueText.setText(operation.getRateApplied() != null ? operation.getRateApplied().toPlainString() : "-");
        binding.rowCommission.valueText.setText(CurrencyFormatter.format(operation.getCommission(), operation.getSourceCurrency()));
        binding.rowTargetCurrency.valueText.setText(dashIfEmpty(operation.getTargetCurrency()));
        binding.rowAgent.valueText.setText(dashIfEmpty(operation.getAgentName()));
        binding.rowStatus.valueText.setText(operation.getStatus() == OperationStatus.ANNULEE
                ? getString(R.string.operation_status_cancelled) : getString(R.string.operation_status_validated));
        binding.rowNotes.valueText.setText(dashIfEmpty(operation.getNotes()));

        if (cancelMenuItem != null) {
            cancelMenuItem.setVisible(viewModel.canCancel(operation));
        }
    }

    private void confirmCancel() {
        if (currentOperation == null) {
            return;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.operation_cancel_confirm_title)
                .setMessage(R.string.operation_cancel_confirm_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_confirm, (dialog, which) ->
                        viewModel.cancelOperation(currentOperation.getId()))
                .show();
    }

    private void onCancelResult(Result<OperationEntity> result) {
        if (binding == null || result == null || result.isLoading()) {
            return;
        }
        if (result.isSuccess()) {
            Snackbar.make(binding.getRoot(), R.string.operation_cancelled_success, Snackbar.LENGTH_SHORT).show();
        } else if (result.isError()) {
            int messageRes = "ALREADY_CANCELLED".equals(result.getMessage())
                    ? R.string.error_already_cancelled : R.string.error_generic;
            Snackbar.make(binding.getRoot(), messageRes, Snackbar.LENGTH_LONG).show();
        }
    }

    private String dashIfEmpty(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }

    private void exportPdf() {
        if (currentOperation == null) {
            return;
        }
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                File file = new PdfReceiptGenerator().generate(requireContext(), currentOperation);
                AppExecutors.getInstance().mainThread(() -> sharePdf(file));
            } catch (IOException e) {
                AppExecutors.getInstance().mainThread(() ->
                        Snackbar.make(binding.getRoot(), R.string.pdf_generation_error, Snackbar.LENGTH_LONG).show());
            }
        });
    }

    private void sharePdf(File file) {
        if (!isAdded() || binding == null) {
            return;
        }
        Intent intent = PdfShareHelper.buildShareIntent(requireContext(), file);
        startActivity(Intent.createChooser(intent, getString(R.string.action_share)));
    }

    @Override
    public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.menu_operation_detail, menu);
        cancelMenuItem = menu.findItem(R.id.action_cancel_operation);
        cancelMenuItem.setVisible(currentOperation != null && viewModel.canCancel(currentOperation));
    }

    @Override
    public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_export_pdf) {
            exportPdf();
            return true;
        }
        if (menuItem.getItemId() == R.id.action_cancel_operation) {
            confirmCancel();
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
