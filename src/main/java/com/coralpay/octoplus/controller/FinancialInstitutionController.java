package com.coralpay.octoplus.controller;


import com.coralpay.octoplus.dto.request.FinancialInstitutionRequest;
import com.coralpay.octoplus.dto.request.ToggleStatusRequest;
import com.coralpay.octoplus.dto.response.FinancialInstitutionResponse;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.service.FinancialInstitutionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/financialinstitution")
@Api(tags = "Financial Institution")
public class FinancialInstitutionController {

    private final FinancialInstitutionService financialInstitutionService;


    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CORALPAY_USER')")
    @PostMapping(value = "/create")
    @ApiOperation("Create Institution")
    public ResponseEntity<FinancialInstitutionResponse> createInstitution(@RequestBody FinancialInstitutionRequest request) {
        FinancialInstitutionResponse response = financialInstitutionService.createInstitution(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CORALPAY_USER')")
    @PutMapping(value = "/update")
    @ApiOperation("Update Institution")
    public ResponseEntity<FinancialInstitutionResponse> updateInstitution(@Validated @RequestBody FinancialInstitutionRequest request) {
        FinancialInstitutionResponse response = financialInstitutionService.updateInstitution(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'ORDINARY', 'CORALPAY_USER')")
    @GetMapping
    @ApiOperation("Get Institution by Id")
    public ResponseEntity<FinancialInstitutionResponse> findById(@RequestParam Long institutionId) {
        FinancialInstitutionResponse response = financialInstitutionService.findInstitution(institutionId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @GetMapping(value = "/list")
    @ApiOperation("Get all Institutions")
    public ResponseEntity<?> listInstitution(@RequestParam(required = false) String name,
                                             @RequestParam(required = false) String bin,
                                             @RequestParam(required = false) String institutionCode,
                                             @RequestParam(defaultValue = "0") Integer page,
                                             @RequestParam(defaultValue = "10") Integer pageSize) {

        Response response = financialInstitutionService.paginatedInstitution(name, bin, institutionCode, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CORALPAY_USER')")
    @PostMapping(value = "/togglestatus")
    @ApiOperation("Toggle Institution status")
    public ResponseEntity<?> toggleInstitutionStatus(@Validated @RequestBody ToggleStatusRequest toggleStatusRequest) {
        FinancialInstitutionResponse response = financialInstitutionService.toggleInstitutionStatus(toggleStatusRequest);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }







}
