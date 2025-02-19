package com.coralpay.octoplus.dto.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.Map;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DashboardMetrics {
    private String responseCode;
    private String responseMessage;
    private BigDecimal totalSuccessfulToday;
    private Long successfulTodayCount;
    private BigDecimal totalFailedToday;
    private Long failedTodayCount;
    private Map<DayOfWeek, BigDecimal> dailySuccessTrend;
    private Map<String, BigDecimal> weeklySuccessTrend;
    private Map<String, BigDecimal> weeklyFailureTrend;
    private Long totalTransactionCount;


    public static DashboardMetrics fromCodeAndDescription(String code, String description) {
        DashboardMetrics dashboardMetrics = new DashboardMetrics();
        dashboardMetrics.setResponseCode(code);
        dashboardMetrics.setResponseMessage(description);
        return dashboardMetrics;
    }
}
