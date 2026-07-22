package com.caisseflow.app.ui.cashregister.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.caisseflow.app.R;
import com.caisseflow.app.data.local.entity.CashClosureEntity;
import com.caisseflow.app.databinding.ItemCashClosureBinding;
import com.caisseflow.app.util.CurrencyFormatter;

import java.util.Objects;

public class CashClosureAdapter extends ListAdapter<CashClosureEntity, CashClosureAdapter.ClosureViewHolder> {

    private static final DiffUtil.ItemCallback<CashClosureEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<CashClosureEntity>() {
        @Override
        public boolean areItemsTheSame(@NonNull CashClosureEntity oldItem, @NonNull CashClosureEntity newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull CashClosureEntity oldItem, @NonNull CashClosureEntity newItem) {
            return Objects.equals(oldItem.getDifference(), newItem.getDifference())
                    && oldItem.getStatus() == newItem.getStatus();
        }
    };

    public CashClosureAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public ClosureViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCashClosureBinding binding = ItemCashClosureBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ClosureViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ClosureViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ClosureViewHolder extends RecyclerView.ViewHolder {
        private final ItemCashClosureBinding binding;

        ClosureViewHolder(ItemCashClosureBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CashClosureEntity closure) {
            android.content.Context context = binding.getRoot().getContext();
            binding.closureDateText.setText(closure.getClosureDate() + " — " + closure.getCurrencyCode());
            binding.closureDetailText.setText(context.getString(R.string.cash_closure_theoretical) + " "
                    + CurrencyFormatter.format(closure.getTheoreticalAmount(), "") + " • "
                    + context.getString(R.string.cash_closure_real) + " "
                    + CurrencyFormatter.format(closure.getRealAmount(), ""));
            binding.differenceText.setText(CurrencyFormatter.formatSigned(closure.getDifference(), closure.getCurrencyCode()));
            boolean discrepancy = closure.getDifference() != null && closure.getDifference().signum() != 0;
            binding.differenceText.setTextColor(context.getColor(discrepancy ? R.color.cf_danger : R.color.cf_success));
        }
    }
}
