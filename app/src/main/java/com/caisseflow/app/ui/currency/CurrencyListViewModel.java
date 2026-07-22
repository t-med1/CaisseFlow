package com.caisseflow.app.ui.currency;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.CurrencyEntity;
import com.caisseflow.app.data.local.entity.ExchangeRateEntity;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.repository.CurrencyRepository;
import com.caisseflow.app.data.repository.ExchangeRateRepository;
import com.caisseflow.app.domain.model.UserRole;
import com.caisseflow.app.util.AppExecutors;
import com.caisseflow.app.util.Constants;
import com.caisseflow.app.util.Result;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CurrencyListViewModel extends ViewModel {

    private final CurrencyRepository currencyRepository;
    private final ExchangeRateRepository exchangeRateRepository;
    private final SessionManager sessionManager;
    private final AppExecutors executors;
    private final MutableLiveData<Result<Void>> refreshResult = new MutableLiveData<>();

    private final MediatorLiveData<List<CurrencyRateItem>> currencyItems = new MediatorLiveData<>();
    private List<CurrencyEntity> latestCurrencies = new ArrayList<>();
    private List<ExchangeRateEntity> latestRates = new ArrayList<>();

    public CurrencyListViewModel(CurrencyRepository currencyRepository, ExchangeRateRepository exchangeRateRepository,
                                  SessionManager sessionManager, AppExecutors executors) {
        this.currencyRepository = currencyRepository;
        this.exchangeRateRepository = exchangeRateRepository;
        this.sessionManager = sessionManager;
        this.executors = executors;

        currencyItems.addSource(currencyRepository.observeAllCurrencies(), currencies -> {
            latestCurrencies = currencies != null ? currencies : new ArrayList<>();
            currencyItems.setValue(mergeItems());
        });
        currencyItems.addSource(exchangeRateRepository.observeRatesForBase(Constants.DEFAULT_BASE_CURRENCY), rates -> {
            latestRates = rates != null ? rates : new ArrayList<>();
            currencyItems.setValue(mergeItems());
        });
    }

    private List<CurrencyRateItem> mergeItems() {
        Map<String, ExchangeRateEntity> ratesByTarget = new HashMap<>();
        for (ExchangeRateEntity rate : latestRates) {
            ratesByTarget.put(rate.getTargetCode(), rate);
        }
        List<CurrencyRateItem> items = new ArrayList<>();
        for (CurrencyEntity currency : latestCurrencies) {
            if (currency.isBase()) {
                items.add(new CurrencyRateItem(currency.getCode(), currency.getName(), true, BigDecimal.ONE, 0L));
            } else {
                ExchangeRateEntity rate = ratesByTarget.get(currency.getCode());
                items.add(new CurrencyRateItem(currency.getCode(), currency.getName(), false,
                        rate != null ? rate.getRate() : null, rate != null ? rate.getFetchedAt() : 0L));
            }
        }
        return items;
    }

    public LiveData<List<CurrencyRateItem>> observeCurrencyItems() {
        return currencyItems;
    }

    public LiveData<Result<Void>> getRefreshResult() {
        return refreshResult;
    }

    public boolean canManageCurrencies() {
        UserRole role = sessionManager.getUserRole();
        return role != null && role.canManageSettings();
    }

    public void refreshRates(Context context) {
        refreshResult.setValue(Result.loading());
        executors.diskIO().execute(() -> {
            List<CurrencyEntity> currencies = currencyRepository.getAllCurrenciesSync();
            List<String> targets = new ArrayList<>();
            for (CurrencyEntity currency : currencies) {
                if (!currency.getCode().equals(Constants.DEFAULT_BASE_CURRENCY)) {
                    targets.add(currency.getCode());
                }
            }
            if (targets.isEmpty()) {
                executors.mainThread(() -> refreshResult.setValue(Result.success(null)));
                return;
            }
            executors.mainThread(() -> exchangeRateRepository.refreshRates(context, Constants.DEFAULT_BASE_CURRENCY, targets,
                    new ExchangeRateRepository.RefreshCallback() {
                        @Override
                        public void onSuccess() {
                            refreshResult.setValue(Result.success(null));
                        }

                        @Override
                        public void onOffline() {
                            refreshResult.setValue(Result.error("OFFLINE"));
                        }

                        @Override
                        public void onError(String message) {
                            refreshResult.setValue(Result.error(message));
                        }
                    }));
        });
    }
}
