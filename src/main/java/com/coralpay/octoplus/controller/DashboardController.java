package com.coralpay.octoplus.controller;

import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.response.DashboardMetrics;
import com.coralpay.octoplus.service.TransactionService;
import com.coralpay.octoplus.util.LoggerUtility;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SuppressWarnings("All")
@RestController
@RequestMapping("/api/dashboard")
@Api(tags = "Dashboard")
public class DashboardController {


    @Autowired
    private TransactionService transactionService;


    @GetMapping("/dashboard-metrics")
    @ApiOperation("Get Dashboard Metrics")
    public ResponseEntity<?> dashboardMetrics(@RequestParam(required = true) Long institutionId) {
        DashboardMetrics response = new DashboardMetrics();
        if (institutionId == null) {
            LoggerUtility.logInfo("dashboardMetrics", "Bad Request. Missing key field: institutionId");
            response = DashboardMetrics.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "institutionId is required");
        }
        response = transactionService.getDashboardMetrics(institutionId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
