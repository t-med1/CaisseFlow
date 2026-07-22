package com.caisseflow.app.ui.cashregister;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.CashBalanceEntity;
import com.caisseflow.app.data.local.entity.CashClosureEntity;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.repository.CashRegisterRepository;
import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.util.InputValidator;
import com.caisseflow.app.util.Result;

import java.math.BigDecimal;

public class CashClosureCreateViewModel extends ViewModel {

    public static class ClosureOutcome {
        public final CashClosureEntity closure;
        public final boolean hasDiscrepancy;

        public ClosureOutcome(CashClosureEntity closure, boolean hasDiscrepancy) {
            this.closure = closure;
            this.hasDiscrepancy = hasDiscrepancy;
        }
    }

    private final CashRegisterRepository cashRegisterRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<Result<ClosureOutcome>> result = new MutableLiveData<>();

    public CashClosureCreateViewModel(CashRegisterRepository cashRegisterRepository, SessionManager sessionManager) {
        this.cashRegisterRepository = cashRegisterRepository;
        this.sessionManager = sessionManager;
    }

    public LiveData<CashBalanceEntity> observeBalance(String currencyCode) {
        return cashRegisterRepository.observeBalance(currencyCode);
    }

    public LiveData<Result<ClosureOutcome>> getResult() {
        return result;
    }

    public boolean canCreateClosure() {
        UserRole role = sessionManager.getUserRole();
        return role != null && !role.isReadOnly();
    }

    public void submit(String currencyCode, BigDecimal realAmount, String notes) {
        if (!InputValidator.isNotBlank(currencyCode)) {
            result.setValue(Result.error("CURRENCY_REQUIRED"));
            return;
        }
        if (realAmount == null) {
            result.setValue(Result.error("AMOUNT_INVALID"));
            return;
        }
        result.setValue(Result.loading());
        cashRegisterRepository.createClosure(currencyCode, realAmount, sessionManager.getUserUid(),
                sessionManager.getUserName(), notes, new CashRegisterRepository.ClosureCallback() {
                    @Override
                    public void onSuccess(CashClosureEntity closure, boolean hasDiscrepancy) {
                        result.setValue(Result.success(new ClosureOutcome(closure, hasDiscrepancy)));
                    }

                    @Override
                    public void onError(String message) {
                        result.setValue(Result.error(message));
                    }
                });
    }
}
