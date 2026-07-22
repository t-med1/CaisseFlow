package com.caisseflow.app.ui.dashboard;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardStats {

    public int totalOperations;
    public int todayOperations;
    public BigDecimal totalVolume = BigDecimal.ZERO;
    public final Map<String, BigDecimal> volumeByCurrency = new LinkedHashMap<>();
    public final Map<String, BigDecimal> volumeByType = new LinkedHashMap<>();

    public final Map<String, BigDecimal> volumeByDay = new LinkedHashMap<>();
}
