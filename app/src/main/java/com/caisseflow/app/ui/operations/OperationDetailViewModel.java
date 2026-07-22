package com.caisseflow.app.ui.operations;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.repository.OperationRepository;
import com.caisseflow.app.domain.model.OperationStatus;
import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.util.Result;

public class OperationDetailViewModel extends ViewModel {

    private final OperationRepository operationRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<Result<OperationEntity>> cancelResult = new MutableLiveData<>();

    public OperationDetailViewModel(OperationRepository operationRepository, SessionManager sessionManager) {
        this.operationRepository = operationRepository;
        this.sessionManager = sessionManager;
    }

    public LiveData<OperationEntity> observeOperation(String operationId) {
        return operationRepository.observeById(operationId);
    }

    public LiveData<Result<OperationEntity>> getCancelResult() {
        return cancelResult;
    }

    public boolean canCancel(OperationEntity operation) {
        UserRole role = sessionManager.getUserRole();
        return operation != null && operation.getStatus() == OperationStatus.VALIDEE
                && role != null && role.canValidateOperation();
    }

    public void cancelOperation(String operationId) {
        cancelResult.setValue(Result.loading());
        operationRepository.cancelOperation(operationId, new OperationRepository.OperationCallback() {
            @Override
            public void onSuccess(OperationEntity operation) {
                cancelResult.setValue(Result.success(operation));
            }

            @Override
            public void onError(String message) {
                cancelResult.setValue(Result.error(message));
            }
        });
    }
}
