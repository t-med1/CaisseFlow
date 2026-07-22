package com.caisseflow.app.ui.cashregister;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.CashClosureEntity;
import com.caisseflow.app.data.repository.CashRegisterRepository;

import java.util.List;

public class CashClosureHistoryViewModel extends ViewModel {

    private final CashRegisterRepository cashRegisterRepository;

    public CashClosureHistoryViewModel(CashRegisterRepository cashRegisterRepository) {
        this.cashRegisterRepository = cashRegisterRepository;
    }

    public LiveData<List<CashClosureEntity>> observeHistory() {
        return cashRegisterRepository.observeClosureHistory();
    }
}
