package com.caisseflow.app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Map;

public class ExchangeRateResponseDto {

    @SerializedName("success")
    private boolean success;

    @SerializedName("base")
    private String base;

    @SerializedName("date")
    private String date;

    @SerializedName("rates")
    private Map<String, Double> rates;

    public boolean isSuccess() {
        return success;
    }

    public String getBase() {
        return base;
    }

    public String getDate() {
        return date;
    }

    public Map<String, Double> getRates() {
        return rates;
    }
}
