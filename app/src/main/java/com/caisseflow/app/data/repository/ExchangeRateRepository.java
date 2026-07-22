package com.caisseflow.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.caisseflow.app.data.local.dao.ExchangeRateDao;
import com.caisseflow.app.data.local.entity.ExchangeRateEntity;
import com.caisseflow.app.data.remote.RetrofitClient;
import com.caisseflow.app.data.remote.api.ExchangeRateApi;
import com.caisseflow.app.data.remote.dto.ExchangeRateResponseDto;
import com.caisseflow.app.domain.model.RateSource;
import com.caisseflow.app.util.AppExecutors;
import com.caisseflow.app.util.NetworkUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExchangeRateRepository {

    public interface RefreshCallback {
        void onSuccess();

        void onOffline();

        void onError(String message);
    }

    private final ExchangeRateDao exchangeRateDao;
    private final ExchangeRateApi exchangeRateApi;
    private final AppExecutors executors;

    public ExchangeRateRepository(ExchangeRateDao exchangeRateDao, AppExecutors executors) {
        this.exchangeRateDao = exchangeRateDao;
        this.exchangeRateApi = RetrofitClient.getExchangeRateApi();
        this.executors = executors;
    }

    public LiveData<List<ExchangeRateEntity>> observeRatesForBase(String baseCode) {
        return exchangeRateDao.observeRatesForBase(baseCode);
    }

    public LiveData<ExchangeRateEntity> observeRate(String baseCode, String targetCode) {
        return exchangeRateDao.observeRate(baseCode, targetCode);
    }

    public ExchangeRateEntity getRateSync(String baseCode, String targetCode) {
        return exchangeRateDao.getRateSync(baseCode, targetCode);
    }

    public void refreshRates(Context context, String baseCode, List<String> targetCodes, RefreshCallback callback) {
        if (!NetworkUtils.isConnected(context)) {
            callback.onOffline();
            return;
        }
        String symbols = String.join(",", targetCodes);
        exchangeRateApi.getLatestRates(baseCode, symbols).enqueue(new Callback<ExchangeRateResponseDto>() {
            @Override
            public void onResponse(Call<ExchangeRateResponseDto> call, Response<ExchangeRateResponseDto> response) {
                ExchangeRateResponseDto body = response.body();
                if (!response.isSuccessful() || body == null || body.getRates() == null) {
                    callback.onError("Réponse invalide du service de taux de change");
                    return;
                }
                executors.diskIO().execute(() -> {
                    List<ExchangeRateEntity> entities = new ArrayList<>();
                    long now = System.currentTimeMillis();
                    for (Map.Entry<String, Double> entry : body.getRates().entrySet()) {
                        entities.add(new ExchangeRateEntity(baseCode, entry.getKey(),
                                BigDecimal.valueOf(entry.getValue()), now, RateSource.REMOTE));
                    }
                    exchangeRateDao.insertAll(entities);
                    executors.mainThread(callback::onSuccess);
                });
            }

            @Override
            public void onFailure(Call<ExchangeRateResponseDto> call, Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Échec réseau");
            }
        });
    }
}
