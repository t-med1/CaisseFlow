package com.caisseflow.app.ui.currency;

import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.CurrencyEntity;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.repository.CurrencyRepository;
import com.caisseflow.app.domain.model.UserRole;

public class CurrencyAddViewModel extends ViewModel {

    private final CurrencyRepository currencyRepository;
    private final SessionManager sessionManager;

    public CurrencyAddViewModel(CurrencyRepository currencyRepository, SessionManager sessionManager) {
        this.currencyRepository = currencyRepository;
        this.sessionManager = sessionManager;
    }

    public boolean canManageCurrencies() {
        UserRole role = sessionManager.getUserRole();
        return role != null && role.canManageSettings();
    }

    public void addCurrency(String code, String name, String symbol) {
        CurrencyEntity currency = new CurrencyEntity(code.toUpperCase(java.util.Locale.ROOT), name, symbol, false, true);
        currencyRepository.addCurrency(currency);
    }
}
