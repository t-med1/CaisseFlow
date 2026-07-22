package com.caisseflow.app.ui.users.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.caisseflow.app.R;
import com.caisseflow.app.data.remote.firebase.RemoteUserSummary;
import com.caisseflow.app.databinding.ItemUserManagementBinding;

import java.util.Objects;

public class UserManagementAdapter extends ListAdapter<RemoteUserSummary, UserManagementAdapter.UserViewHolder> {

    public interface OnChangeRoleClickListener {
        void onChangeRoleClick(RemoteUserSummary user);
    }

    private final OnChangeRoleClickListener listener;
    private final String currentUid;

    public UserManagementAdapter(OnChangeRoleClickListener listener, String currentUid) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        this.currentUid = currentUid;
    }

    private static final DiffUtil.ItemCallback<RemoteUserSummary> DIFF_CALLBACK = new DiffUtil.ItemCallback<RemoteUserSummary>() {
        @Override
        public boolean areItemsTheSame(@NonNull RemoteUserSummary oldItem, @NonNull RemoteUserSummary newItem) {
            return Objects.equals(oldItem.getUid(), newItem.getUid());
        }

        @Override
        public boolean areContentsTheSame(@NonNull RemoteUserSummary oldItem, @NonNull RemoteUserSummary newItem) {
            return oldItem.getRole() == newItem.getRole()
                    && Objects.equals(oldItem.getName(), newItem.getName())
                    && Objects.equals(oldItem.getEmail(), newItem.getEmail());
        }
    };

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemUserManagementBinding binding = ItemUserManagementBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new UserViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.bind(getItem(position), listener, currentUid);
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        private final ItemUserManagementBinding binding;

        UserViewHolder(ItemUserManagementBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(RemoteUserSummary user, OnChangeRoleClickListener listener, String currentUid) {
            android.content.Context context = binding.getRoot().getContext();

            String name = user.getName() != null && !user.getName().isEmpty() ? user.getName() : user.getEmail();
            boolean isCurrentUser = user.getUid() != null && user.getUid().equals(currentUid);
            binding.userNameText.setText(isCurrentUser
                    ? context.getString(R.string.user_management_you_suffix, name) : name);

            binding.userEmailText.setText(user.getEmail());
            binding.userRoleText.setText(user.getRole() != null
                    ? context.getString(user.getRole().getLabelResId()) : "-");

            binding.changeRoleButton.setOnClickListener(v -> listener.onChangeRoleClick(user));
        }
    }
}
