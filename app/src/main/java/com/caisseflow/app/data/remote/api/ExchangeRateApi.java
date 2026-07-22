package com.caisseflow.app.data.remote.api;

import com.caisseflow.app.data.remote.dto.ExchangeRateResponseDto;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ExchangeRateApi {

    @GET("latest")
    Call<ExchangeRateResponseDto> getLatestRates(
            @Query("base") String baseCurrency,
            @Query("symbols") String commaSeparatedSymbols);
}
