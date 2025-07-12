package com.coralpay.octoplus.controller;


import com.coralpay.octoplus.dto.request.CardProductRequest;
import com.coralpay.octoplus.dto.request.FeeProductRequest;
import com.coralpay.octoplus.dto.request.VelocityProductRequest;
import com.coralpay.octoplus.dto.response.CardFeeResponse;
import com.coralpay.octoplus.dto.response.CardProductResponse;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.dto.response.VelocityProfileResponse;
import com.coralpay.octoplus.service.CardProductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/cardproduct")
@Api(tags = "Card Product")
public class CardProductController {

    private final CardProductService cardProductService;

    @PreAuthorize("hasAnyAuthority('MAKER')")
    @PostMapping(value = "/initiatecreatecardproduct")
    @ApiOperation("Initiate Create Card Product")
    public ResponseEntity<CardProductResponse> createCardProduct(@RequestBody CardProductRequest request) {
        CardProductResponse response = cardProductService.initiateCreateCardProduct(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('MAKER')")
    @PostMapping(value = "/initiateupdatecardproduct")
    @ApiOperation("Initiate Update Card Product")
    public ResponseEntity<CardProductResponse> initiateUpdateCardProduct(@RequestBody CardProductRequest request) {
        CardProductResponse response = cardProductService.initiateUpdateCardProduct(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @GetMapping
    @ApiOperation("Get Card Product by Id")
    public ResponseEntity<CardProductResponse> findCardProduct(@RequestParam Long id) {
        CardProductResponse response = cardProductService.findCardProduct(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @GetMapping(value = "/list")
    @ApiOperation("Get all Card Products")
    public ResponseEntity<?> listCardProduct(@RequestParam(required = false) String name,
                                             @RequestParam(required = false) String code,
                                             @RequestParam(defaultValue = "0") Integer page,
                                             @RequestParam(defaultValue = "10") Integer pageSize) {
        Response response = cardProductService.paginatedCardProduct(name, code, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @PostMapping("/{cardProductId}/fees")
    @ApiOperation("Add Card Product Fees")
    public ResponseEntity<?> addCardProductFees(@Valid @PathVariable Long cardProductId, @Valid @RequestBody FeeProductRequest request) {

        CardFeeResponse response = cardProductService.addCardProductFees(cardProductId,  request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @PostMapping("/{cardProductId}/velocityprofiles")
    @ApiOperation("Add Card Product Velocity profiles")
    public ResponseEntity<?> addCardProductVP(@Valid @PathVariable Long cardProductId, @Valid @RequestBody VelocityProductRequest request) {

        VelocityProfileResponse response = cardProductService.addCardProductVP(cardProductId,  request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
