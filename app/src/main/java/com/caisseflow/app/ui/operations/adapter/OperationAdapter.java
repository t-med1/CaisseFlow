package com.caisseflow.app.ui.operations.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.caisseflow.app.R;
import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.databinding.ItemOperationBinding;
import com.caisseflow.app.domain.model.SyncStatus;
import com.caisseflow.app.util.CurrencyFormatter;
import com.caisseflow.app.util.DateUtils;

import java.util.Objects;

public class OperationAdapter extends ListAdapter<OperationEntity, OperationAdapter.OperationViewHolder> {

    public interface OnOperationClickListener {
        void onOperationClick(OperationEntity operation);
    }

    private final OnOperationClickListener listener;

    public OperationAdapter(OnOperationClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<OperationEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<OperationEntity>() {
        @Override
        public boolean areItemsTheSame(@NonNull OperationEntity oldItem, @NonNull OperationEntity newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull OperationEntity oldItem, @NonNull OperationEntity newItem) {
            return Objects.equals(oldItem.getAmount(), newItem.getAmount())
                    && oldItem.getSyncStatus() == newItem.getSyncStatus()
                    && Objects.equals(oldItem.getClientName(), newItem.getClientName())
                    && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
        }
    };

    @NonNull
    @Override
    public OperationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOperationBinding binding = ItemOperationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OperationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OperationViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class OperationViewHolder extends RecyclerView.ViewHolder {
        private final ItemOperationBinding binding;

        OperationViewHolder(ItemOperationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(OperationEntity operation, OnOperationClickListener listener) {
            android.content.Context context = binding.getRoot().getContext();

            binding.clientNameText.setText(operation.getClientName() != null && !operation.getClientName().isEmpty()
                    ? operation.getClientName() : context.getString(R.string.operation_detail_title));

            String typeLabel = operation.getType() != null
                    ? context.getString(operation.getType().getLabelResId()) : "";
            binding.typeAndDateText.setText(typeLabel + " • " + DateUtils.formatDisplayDateTime(operation.getCreatedAt()));

            binding.amountText.setText(CurrencyFormatter.format(operation.getAmount(), operation.getSourceCurrency()));

            SyncStatus syncStatus = operation.getSyncStatus();
            if (syncStatus == SyncStatus.SYNCED) {
                binding.syncBadge.setText(R.string.sync_status_synced);
                binding.syncBadge.setBackgroundResource(R.drawable.bg_badge_success);
            } else if (syncStatus == SyncStatus.CONFLICT) {
                binding.syncBadge.setText(R.string.sync_status_conflict);
                binding.syncBadge.setBackgroundResource(R.drawable.bg_badge_danger);
            } else {
                binding.syncBadge.setText(R.string.sync_status_pending);
                binding.syncBadge.setBackgroundResource(R.drawable.bg_badge_warning);
            }

            binding.getRoot().setOnClickListener(v -> listener.onOperationClick(operation));
        }
    }
}
