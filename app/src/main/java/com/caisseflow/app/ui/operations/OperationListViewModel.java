package com.caisseflow.app.ui.operations;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.repository.OperationRepository;
import com.caisseflow.app.domain.model.UserRole;

import java.util.List;

public class OperationListViewModel extends ViewModel {

    private final OperationRepository operationRepository;
    private final SessionManager sessionManager;

    private final MediatorLiveData<List<OperationEntity>> filteredOperations = new MediatorLiveData<>();
    private LiveData<List<OperationEntity>> currentSource;

    private String typeFilter = "ALL";
    private String query = "";

    public OperationListViewModel(OperationRepository operationRepository, SessionManager sessionManager) {
        this.operationRepository = operationRepository;
        this.sessionManager = sessionManager;
        reload();
    }

    public boolean canCreateOperation() {
        UserRole role = sessionManager.getUserRole();
        return role != null && role.canCreateOperation();
    }

    public LiveData<List<OperationEntity>> getFilteredOperations() {
        return filteredOperations;
    }

    public void setTypeFilter(String typeFilter) {
        this.typeFilter = typeFilter;
        reload();
    }

    public void setQuery(String query) {
        this.query = query != null ? query : "";
        reload();
    }

    private void reload() {
        if (currentSource != null) {
            filteredOperations.removeSource(currentSource);
        }
        currentSource = operationRepository.observeFiltered(typeFilter, query, 0L, Long.MAX_VALUE);
        filteredOperations.addSource(currentSource, filteredOperations::setValue);
    }
}
