package com.caisseflow.app.data.remote;

import com.caisseflow.app.BuildConfig;
import com.caisseflow.app.data.remote.api.ExchangeRateApi;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {

    private static volatile ExchangeRateApi exchangeRateApi;

    private RetrofitClient() {
    }

    public static ExchangeRateApi getExchangeRateApi() {
        if (exchangeRateApi == null) {
            synchronized (RetrofitClient.class) {
                if (exchangeRateApi == null) {
                    HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
                    logging.setLevel(BuildConfig.DEBUG
                            ? HttpLoggingInterceptor.Level.BODY
                            : HttpLoggingInterceptor.Level.NONE);

                    OkHttpClient client = new OkHttpClient.Builder()
                            .addInterceptor(logging)
                            .connectTimeout(15, TimeUnit.SECONDS)
                            .readTimeout(15, TimeUnit.SECONDS)
                            .build();

                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(BuildConfig.EXCHANGE_RATE_BASE_URL)
                            .client(client)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();

                    exchangeRateApi = retrofit.create(ExchangeRateApi.class);
                }
            }
        }
        return exchangeRateApi;
    }
}
