package com.coralpay.jcard.controller;


import com.coralpay.jcard.dto.request.FinancialInstitutionRequest;
import com.coralpay.jcard.dto.request.ToggleStatusRequest;
import com.coralpay.jcard.dto.response.FinancialInstitutionResponse;
import com.coralpay.jcard.dto.response.Response;
import com.coralpay.jcard.service.FinancialInstitutionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/financialinstitution")
@Api(tags = "Institution Management")
public class FinancialInstitutionController {

    private final FinancialInstitutionService financialInstitutionService;


    @PostMapping(value = "/create")
    @ApiOperation("Create Institution")
    public ResponseEntity<FinancialInstitutionResponse> createInstitution(@RequestBody FinancialInstitutionRequest request) {
        FinancialInstitutionResponse response = financialInstitutionService.createInstitution(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping(value = "/update")
    @ApiOperation("Update Institution")
    public ResponseEntity<FinancialInstitutionResponse> updateInstitution(@Validated @RequestBody FinancialInstitutionRequest request) {
        FinancialInstitutionResponse response = financialInstitutionService.updateInstitution(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping
    @ApiOperation("Get Institution by Id")
    public ResponseEntity<FinancialInstitutionResponse> findById(@RequestParam Long institutionId) {
        FinancialInstitutionResponse response = financialInstitutionService.findInstitution(institutionId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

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

    @PostMapping(value = "/togglestatus")
    @ApiOperation("Toggle Institution status")
    public ResponseEntity<?> toggleInstitutionStatus(@Validated @RequestBody ToggleStatusRequest toggleStatusRequest) {
        FinancialInstitutionResponse response = financialInstitutionService.toggleInstitutionStatus(toggleStatusRequest);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }







}
