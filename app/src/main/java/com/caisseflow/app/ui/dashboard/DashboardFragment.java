package com.caisseflow.app.ui.dashboard;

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
import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.databinding.FragmentDashboardBinding;
import com.caisseflow.app.databinding.ItemBalanceChipBinding;
import com.caisseflow.app.di.ViewModelFactory;
import com.caisseflow.app.ui.common.AnimationUtils;
import com.caisseflow.app.ui.operations.adapter.OperationAdapter;
import com.caisseflow.app.util.CurrencyFormatter;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private OperationAdapter recentActivityAdapter;
    private boolean firstStatsLoaded = false;
    private boolean closurePending = false;
    private boolean hasConflicts = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this, ViewModelFactory.from(this)).get(DashboardViewModel.class);

        binding.greetingText.setText(getString(R.string.dashboard_greeting, viewModel.getUserName()));
        setupCharts();
        setupRecentActivity();
        binding.shimmerContainer.getRoot().startShimmer();

        binding.swipeRefresh.setOnRefreshListener(() -> {
            Integer period = viewModel.getSelectedPeriodDays().getValue();
            viewModel.loadStats(period != null ? period : 7);
        });

        binding.chip7d.setOnClickListener(v -> viewModel.loadStats(7));
        binding.chip30d.setOnClickListener(v -> viewModel.loadStats(30));
        binding.chip90d.setOnClickListener(v -> viewModel.loadStats(90));

        binding.seeAllOperationsButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.operationListFragment));

        viewModel.getStats().observe(getViewLifecycleOwner(), this::renderStats);

        viewModel.observePendingSyncCount().observe(getViewLifecycleOwner(), count ->
                AnimationUtils.animateCount(binding.pendingSyncText, count != null ? count : 0, 400));

        viewModel.observeOpenClosures().observe(getViewLifecycleOwner(), openClosures -> {
            closurePending = openClosures != null && !openClosures.isEmpty();
            binding.closurePendingCard.setVisibility(closurePending ? View.VISIBLE : View.GONE);
            updateAlertsSectionVisibility();
        });

        viewModel.observeConflictCount().observe(getViewLifecycleOwner(), this::renderConflictAlert);

        viewModel.observeCashBalances().observe(getViewLifecycleOwner(), this::renderGlobalBalances);

        viewModel.observeRecentOperations().observe(getViewLifecycleOwner(), this::renderRecentActivity);
    }

    private void setupRecentActivity() {
        recentActivityAdapter = new OperationAdapter(this::onRecentOperationClick);
        binding.recentActivityRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recentActivityRecyclerView.setAdapter(recentActivityAdapter);
    }

    private void onRecentOperationClick(OperationEntity operation) {
        Bundle args = new Bundle();
        args.putString("operationId", operation.getId());
        NavHostFragment.findNavController(this).navigate(R.id.action_dashboard_to_operationDetail, args);
    }

    private void renderRecentActivity(List<OperationEntity> operations) {
        if (binding == null) {
            return;
        }
        boolean isEmpty = operations == null || operations.isEmpty();
        recentActivityAdapter.submitList(operations);
        binding.recentActivityRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.noRecentActivityText.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private void renderGlobalBalances(List<CashBalanceEntity> balances) {
        if (binding == null) {
            return;
        }
        binding.globalBalanceContainer.removeAllViews();
        if (balances == null) {
            return;
        }
        for (CashBalanceEntity balance : balances) {
            ItemBalanceChipBinding chip = ItemBalanceChipBinding.inflate(
                    getLayoutInflater(), binding.globalBalanceContainer, false);
            chip.balanceChipCurrencyText.setText(balance.getCurrencyCode());
            chip.balanceChipAmountText.setText(CurrencyFormatter.format(balance.getAmount(), balance.getCurrencyCode()));
            binding.globalBalanceContainer.addView(chip.getRoot());
        }
    }

    private void renderConflictAlert(Integer count) {
        if (binding == null) {
            return;
        }
        int conflictCount = count != null ? count : 0;
        hasConflicts = conflictCount > 0;
        binding.conflictAlertCard.setVisibility(hasConflicts ? View.VISIBLE : View.GONE);
        if (hasConflicts) {
            binding.conflictAlertBody.setText(getString(R.string.dashboard_alert_conflict_body, conflictCount));
        }
        updateAlertsSectionVisibility();
    }

    private void updateAlertsSectionVisibility() {
        if (binding == null) {
            return;
        }
        binding.alertsSection.setVisibility(closurePending || hasConflicts ? View.VISIBLE : View.GONE);
    }

    private void setupCharts() {
        binding.currencyPieChart.getDescription().setEnabled(false);
        binding.currencyPieChart.setUsePercentValues(true);
        binding.currencyPieChart.setHoleRadius(45f);
        binding.currencyPieChart.setDrawEntryLabels(false);

        binding.typeBarChart.getDescription().setEnabled(false);
        binding.typeBarChart.getAxisRight().setEnabled(false);
        binding.typeBarChart.getLegend().setEnabled(false);
        binding.typeBarChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        binding.typeBarChart.getXAxis().setGranularity(1f);

        binding.trendLineChart.getDescription().setEnabled(false);
        binding.trendLineChart.getAxisRight().setEnabled(false);
        binding.trendLineChart.getLegend().setEnabled(false);
        binding.trendLineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        binding.trendLineChart.getXAxis().setGranularity(1f);
    }

    private void renderStats(DashboardStats stats) {
        if (stats == null || binding == null) {
            return;
        }
        if (!firstStatsLoaded) {
            firstStatsLoaded = true;
            binding.shimmerContainer.getRoot().stopShimmer();
            binding.shimmerContainer.getRoot().setVisibility(View.GONE);
        }
        AnimationUtils.animateCount(binding.totalOperationsText, stats.totalOperations, 600);
        AnimationUtils.animateCount(binding.todayOperationsText, stats.todayOperations, 600);
        renderPieChart(stats.volumeByCurrency);
        renderBarChart(stats.volumeByType);
        renderLineChart(stats.volumeByDay);
    }

    private void renderPieChart(Map<String, BigDecimal> volumeByCurrency) {
        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : volumeByCurrency.entrySet()) {
            entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
        }
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(chartPalette());
        dataSet.setValueTextSize(11f);
        binding.currencyPieChart.setData(new PieData(dataSet));
        binding.currencyPieChart.animateY(700);
    }

    private void renderBarChart(Map<String, BigDecimal> volumeByType) {
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>(volumeByType.keySet());
        for (int i = 0; i < labels.size(); i++) {
            entries.add(new BarEntry(i, volumeByType.get(labels.get(i)).floatValue()));
        }
        BarDataSet dataSet = new BarDataSet(entries, "");
        dataSet.setColors(chartPalette());
        binding.typeBarChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        binding.typeBarChart.setData(new BarData(dataSet));
        binding.typeBarChart.animateY(700);
    }

    private void renderLineChart(Map<String, BigDecimal> volumeByDay) {
        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>(volumeByDay.keySet());
        for (int i = 0; i < labels.size(); i++) {
            entries.add(new Entry(i, volumeByDay.get(labels.get(i)).floatValue()));
        }
        LineDataSet dataSet = new LineDataSet(entries, "");
        dataSet.setColor(getResources().getColor(R.color.cf_primary, requireContext().getTheme()));
        dataSet.setCircleColor(getResources().getColor(R.color.cf_primary, requireContext().getTheme()));
        dataSet.setDrawFilled(true);
        dataSet.setLineWidth(2f);
        binding.trendLineChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        binding.trendLineChart.setData(new LineData(dataSet));
        binding.trendLineChart.animateX(700);

        binding.swipeRefresh.setRefreshing(false);
    }

    private int[] chartPalette() {
        return new int[]{
                getResources().getColor(R.color.cf_primary, requireContext().getTheme()),
                getResources().getColor(R.color.cf_secondary, requireContext().getTheme()),
                getResources().getColor(R.color.cf_tertiary, requireContext().getTheme()),
                getResources().getColor(R.color.cf_error, requireContext().getTheme()),
                getResources().getColor(R.color.cf_neutral_gray, requireContext().getTheme())
        };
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
