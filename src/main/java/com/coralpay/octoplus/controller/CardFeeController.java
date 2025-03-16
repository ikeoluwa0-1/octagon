package com.coralpay.octoplus.controller;

import com.coralpay.octoplus.dto.request.CardFeeRequest;
import com.coralpay.octoplus.dto.request.FeeProductRequest;
import com.coralpay.octoplus.dto.response.CardFeeResponse;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.service.CardFeeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/cardfee")
@Api(tags = "Card Fee")
public class CardFeeController {

    private final CardFeeService cardFeeService;


    @PreAuthorize("hasAnyAuthority('MAKER')")
    @PostMapping(value = "/initiatecreatefee")
    @ApiOperation("Initiate Create Fee")
    public ResponseEntity<CardFeeResponse> initiateCreateFee(@RequestBody CardFeeRequest request) {
        CardFeeResponse response = cardFeeService.initiateCreateFee(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('MAKER')")
    @PostMapping(value = "/initiateupdatefee")
    @ApiOperation("Initiate Update Fee")
    public ResponseEntity<CardFeeResponse> initiateUpdateFee(@RequestBody CardFeeRequest request) {
        CardFeeResponse response = cardFeeService.initiateUpdateFee(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @GetMapping
    @ApiOperation("Get Fee by Id")
    public ResponseEntity<CardFeeResponse> findById(@RequestParam Long feeId) {
        CardFeeResponse response = cardFeeService.findFee(feeId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @GetMapping(value = "/list")
    @ApiOperation("Get all Fees")
    public ResponseEntity<?> listFee(@RequestParam(required = false) String name,
                                             @RequestParam(required = false) String type,
                                             @RequestParam(required = false) BigDecimal amount,
                                             @RequestParam(defaultValue = "0") Integer page,
                                             @RequestParam(defaultValue = "10") Integer pageSize) {
        Response response = cardFeeService.paginatedFee(name, type, amount, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @PostMapping("/{cardProductId}/fees")
    @ApiOperation("Add or Remove Card Product Fees")
    public ResponseEntity<?> updateCardProductFees(@Valid @PathVariable Long cardProductId, @Valid @RequestBody FeeProductRequest request) {

        boolean isAdding = "add".equalsIgnoreCase(request.getAction());
        CardFeeResponse response = cardFeeService.addOrRemoveFee(cardProductId,  request.getFees(), isAdding);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
