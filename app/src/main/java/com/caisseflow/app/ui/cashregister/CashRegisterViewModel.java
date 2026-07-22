package com.caisseflow.app.ui.cashregister;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.CashBalanceEntity;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.repository.CashRegisterRepository;
import com.caisseflow.app.domain.model.UserRole;

import java.util.List;

public class CashRegisterViewModel extends ViewModel {

    private final CashRegisterRepository cashRegisterRepository;
    private final SessionManager sessionManager;

    public CashRegisterViewModel(CashRegisterRepository cashRegisterRepository, SessionManager sessionManager) {
        this.cashRegisterRepository = cashRegisterRepository;
        this.sessionManager = sessionManager;
    }

    public LiveData<List<CashBalanceEntity>> observeBalances() {
        return cashRegisterRepository.observeBalances();
    }

    public boolean canCreateClosure() {
        UserRole role = sessionManager.getUserRole();
        return role != null && !role.isReadOnly();
    }
}
