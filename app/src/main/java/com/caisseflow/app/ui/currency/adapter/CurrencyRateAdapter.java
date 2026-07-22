package com.caisseflow.app.ui.currency.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.caisseflow.app.R;
import com.caisseflow.app.databinding.ItemCurrencyBinding;
import com.caisseflow.app.ui.currency.CurrencyRateItem;
import com.caisseflow.app.util.DateUtils;

import java.util.Objects;

public class CurrencyRateAdapter extends ListAdapter<CurrencyRateItem, CurrencyRateAdapter.CurrencyViewHolder> {

    private static final DiffUtil.ItemCallback<CurrencyRateItem> DIFF_CALLBACK = new DiffUtil.ItemCallback<CurrencyRateItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull CurrencyRateItem oldItem, @NonNull CurrencyRateItem newItem) {
            return oldItem.code.equals(newItem.code);
        }

        @Override
        public boolean areContentsTheSame(@NonNull CurrencyRateItem oldItem, @NonNull CurrencyRateItem newItem) {
            return Objects.equals(oldItem.rate, newItem.rate) && oldItem.fetchedAt == newItem.fetchedAt;
        }
    };

    public CurrencyRateAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public CurrencyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCurrencyBinding binding = ItemCurrencyBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new CurrencyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CurrencyViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class CurrencyViewHolder extends RecyclerView.ViewHolder {
        private final ItemCurrencyBinding binding;

        CurrencyViewHolder(ItemCurrencyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CurrencyRateItem item) {
            android.content.Context context = binding.getRoot().getContext();
            binding.currencyCodeText.setText(item.code + " — " + item.name);

            if (item.isBase) {
                binding.rateValueText.setText(context.getString(R.string.currency_base));
                binding.rateUpdatedText.setText("");
            } else if (item.rate != null) {
                binding.rateValueText.setText(item.rate.toPlainString());
                binding.rateUpdatedText.setText(item.fetchedAt > 0
                        ? context.getString(R.string.currency_rate_updated_at, DateUtils.formatDisplayDateTime(item.fetchedAt))
                        : context.getString(R.string.currency_rate_offline_badge));
            } else {
                binding.rateValueText.setText("-");
                binding.rateUpdatedText.setText(R.string.currency_rate_offline_badge);
            }
        }
    }
}
