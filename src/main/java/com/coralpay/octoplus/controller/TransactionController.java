package com.coralpay.octoplus.controller;

import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.enums.AccountType;
import com.coralpay.octoplus.enums.EventType;
import com.coralpay.octoplus.enums.Status;
import com.coralpay.octoplus.model.TransactionRecord;
import com.coralpay.octoplus.service.TransactionRecordsDownloadService;
import com.coralpay.octoplus.service.TransactionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
@Api(tags = "Transaction")
public class TransactionController {
    private final TransactionService transactionService;

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'INSTITUTION_USER', 'CORALPAY_USER')")
    @GetMapping(value = "/transactionlist")
    @ApiOperation("Get all Transaction Records")
    public ResponseEntity<?> listTransactionRecords(
            @RequestParam(required = false) Long institutionId,
            @RequestParam(required = false) AccountType accountType,
            @RequestParam(required = false) String token,
            @RequestParam(required = false) String cardNo,
            @RequestParam(required = false) EventType eventType,
            @RequestParam(required = false) String stan,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String rrn,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Response response = transactionService.paginatedTransactionRecords(
                institutionId, accountType, token, cardNo, eventType, stan, status, rrn, startDate, endDate, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'INSTITUTION_USER', 'CORALPAY_USER')")
    @GetMapping(value = "/transactionlist/institutionId")
    @ApiOperation("Get all Transaction Records by Institution ID")
    public ResponseEntity<?> listTransactionRecordsByInstitution(
            @RequestParam Long institutionId,
            @RequestParam(required = false) AccountType accountType,
            @RequestParam(required = false) String token,
            @RequestParam(required = false) String cardNo,
            @RequestParam(required = false) EventType eventType,
            @RequestParam(required = false) String stan,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String rrn,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Response response = transactionService.paginatedTransactionRecordsByInstitution(
                institutionId, accountType, token, cardNo, eventType, stan, status, rrn, startDate, endDate, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'INSTITUTION_USER', 'CORALPAY_USER')")
    @GetMapping(value = "/transaction/{transactionId}")
    @ApiOperation("Get Transaction Details by ID")
    public ResponseEntity<?> getTransactionDetails(@PathVariable("transactionId") Long transactionId) {
        return ResponseEntity.ok(transactionService.getTransactionDetailsById(transactionId));
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'INSTITUTION_USER', 'CORALPAY_USER')")
    @GetMapping("/transactiondownload")
    @ApiOperation("Download Transaction Record")
    public ModelAndView downloadTransactionRecords(
            @RequestParam(required = false) Long institutionId,
            @RequestParam(required = false) String accountType,
            @RequestParam(required = false) String token,
            @RequestParam(required = false) String cardNo,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String stan,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String rrn,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "10") int pageSize) {

        List<TransactionRecord> transactionRecords = transactionService.getFilteredTransactionRecords(
                institutionId, accountType, token, cardNo, eventType, stan, status, rrn, startDate, endDate, offset, pageSize);

        ModelAndView modelAndView = new ModelAndView(new TransactionRecordsDownloadService());
        modelAndView.addObject("list", transactionRecords);

        return modelAndView;
    }

}
