package com.caisseflow.app.ui.cashregister.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.caisseflow.app.data.local.entity.CashBalanceEntity;
import com.caisseflow.app.databinding.ItemCashBalanceBinding;
import com.caisseflow.app.util.CurrencyFormatter;

import java.util.Objects;

public class CashBalanceAdapter extends ListAdapter<CashBalanceEntity, CashBalanceAdapter.BalanceViewHolder> {

    public interface OnCloseClickListener {
        void onCloseClick(CashBalanceEntity balance);
    }

    private final OnCloseClickListener listener;
    private boolean canClose = true;

    public CashBalanceAdapter(OnCloseClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setCanClose(boolean canClose) {
        this.canClose = canClose;
        notifyDataSetChanged();
    }

    private static final DiffUtil.ItemCallback<CashBalanceEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<CashBalanceEntity>() {
        @Override
        public boolean areItemsTheSame(@NonNull CashBalanceEntity oldItem, @NonNull CashBalanceEntity newItem) {
            return oldItem.getCurrencyCode().equals(newItem.getCurrencyCode());
        }

        @Override
        public boolean areContentsTheSame(@NonNull CashBalanceEntity oldItem, @NonNull CashBalanceEntity newItem) {
            return Objects.equals(oldItem.getAmount(), newItem.getAmount());
        }
    };

    @NonNull
    @Override
    public BalanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCashBalanceBinding binding = ItemCashBalanceBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new BalanceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BalanceViewHolder holder, int position) {
        holder.bind(getItem(position), listener, canClose);
    }

    static class BalanceViewHolder extends RecyclerView.ViewHolder {
        private final ItemCashBalanceBinding binding;

        BalanceViewHolder(ItemCashBalanceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CashBalanceEntity balance, OnCloseClickListener listener, boolean canClose) {
            binding.currencyCodeText.setText(balance.getCurrencyCode());
            binding.balanceAmountText.setText(CurrencyFormatter.format(balance.getAmount(), balance.getCurrencyCode()));
            binding.closeButton.setVisibility(canClose ? android.view.View.VISIBLE : android.view.View.GONE);
            binding.closeButton.setOnClickListener(v -> listener.onCloseClick(balance));
        }
    }
}
