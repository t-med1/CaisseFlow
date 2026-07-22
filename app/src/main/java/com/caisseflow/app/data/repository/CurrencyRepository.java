package com.caisseflow.app.data.repository;

import androidx.lifecycle.LiveData;

import com.caisseflow.app.data.local.dao.CurrencyDao;
import com.caisseflow.app.data.local.entity.CurrencyEntity;
import com.caisseflow.app.util.AppExecutors;
import com.caisseflow.app.util.Constants;

import java.util.Arrays;
import java.util.List;

public class CurrencyRepository {

    private final CurrencyDao currencyDao;
    private final AppExecutors executors;

    public CurrencyRepository(CurrencyDao currencyDao, AppExecutors executors) {
        this.currencyDao = currencyDao;
        this.executors = executors;
    }

    public LiveData<List<CurrencyEntity>> observeActiveCurrencies() {
        return currencyDao.observeActive();
    }

    public LiveData<List<CurrencyEntity>> observeAllCurrencies() {
        return currencyDao.observeAll();
    }

    public List<CurrencyEntity> getAllCurrenciesSync() {
        return currencyDao.getAllSync();
    }

    public void addCurrency(CurrencyEntity currency) {
        executors.diskIO().execute(() -> currencyDao.insert(currency));
    }

    public void updateCurrency(CurrencyEntity currency) {
        executors.diskIO().execute(() -> currencyDao.update(currency));
    }

    public void seedDefaultCurrenciesIfEmpty() {
        executors.diskIO().execute(() -> {
            if (currencyDao.countSync() == 0) {
                List<CurrencyEntity> defaults = Arrays.asList(
                        new CurrencyEntity(Constants.DEFAULT_BASE_CURRENCY, "Dirham marocain", "DH", true, true),
                        new CurrencyEntity("EUR", "Euro", "€", false, true),
                        new CurrencyEntity("USD", "Dollar américain", "$", false, true),
                        new CurrencyEntity("GBP", "Livre sterling", "£", false, true)
                );
                currencyDao.insertAll(defaults);
            }
        });
    }
}
