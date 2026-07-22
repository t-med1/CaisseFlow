package com.caisseflow.app.ui.cashregister;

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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.caisseflow.app.R;
import com.caisseflow.app.data.local.entity.CashClosureEntity;
import com.caisseflow.app.databinding.FragmentCashClosureHistoryBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.pdf.PdfClosureReportGenerator;
import com.caisseflow.app.pdf.PdfShareHelper;
import com.caisseflow.app.ui.cashregister.adapter.CashClosureAdapter;
import com.caisseflow.app.util.AppExecutors;
import com.caisseflow.app.util.DateUtils;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CashClosureHistoryFragment extends Fragment implements MenuProvider {

    private FragmentCashClosureHistoryBinding binding;
    private CashClosureHistoryViewModel viewModel;
    private CashClosureAdapter adapter;
    private List<CashClosureEntity> latestClosures = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCashClosureHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(CashClosureHistoryViewModel.class);
        requireActivity().addMenuProvider(this, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        adapter = new CashClosureAdapter();
        binding.closuresRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.closuresRecyclerView.setAdapter(adapter);
        binding.emptyState.emptyStateText.setText(R.string.empty_state_default);

        viewModel.observeHistory().observe(getViewLifecycleOwner(), this::renderList);
    }

    private void renderList(List<CashClosureEntity> closures) {
        latestClosures = closures != null ? closures : new ArrayList<>();
        adapter.submitList(latestClosures);
        boolean isEmpty = latestClosures.isEmpty();
        binding.emptyState.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.closuresRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void exportTodayReport() {
        String today = DateUtils.todayIso();
        List<CashClosureEntity> todayClosures = new ArrayList<>();
        for (CashClosureEntity closure : latestClosures) {
            if (today.equals(closure.getClosureDate())) {
                todayClosures.add(closure);
            }
        }
        if (todayClosures.isEmpty()) {
            Snackbar.make(binding.getRoot(), R.string.empty_state_default, Snackbar.LENGTH_LONG).show();
            return;
        }
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                File file = new PdfClosureReportGenerator().generate(requireContext(), todayClosures, today);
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
        menuInflater.inflate(R.menu.menu_cash_closure_history, menu);
    }

    @Override
    public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_export_pdf) {
            exportTodayReport();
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
