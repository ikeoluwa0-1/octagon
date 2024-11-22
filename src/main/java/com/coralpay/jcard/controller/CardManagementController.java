package com.coralpay.jcard.controller;

import com.coralpay.jcard.dto.request.*;
import com.coralpay.jcard.dto.response.CreateCardResponse;
import com.coralpay.jcard.dto.response.Response;
import com.coralpay.jcard.service.CardManagementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/card")
@Api(tags = "Card Management")
public class CardManagementController {

    private final CardManagementService cardManagementService;

    @PutMapping(value = "/{token}/activate")
    @ApiOperation("Activate Card")
    public ResponseEntity<Response> activateCard(@PathVariable String token) {
        Response response = cardManagementService.activateCard(token);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping(value = "/{token}/resetpin")
    @ApiOperation("Card PIN Reset")
    public ResponseEntity<Response> resetPin(
            @PathVariable String token,
            @RequestBody CardResetPinRequest request) {
        Response response = cardManagementService.resetPin(request, token);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/createcard")
    @ApiOperation("Create Card")
    public ResponseEntity<CreateCardResponse> createCard(@RequestBody CreateCardRequest cardRequest) {
        CreateCardResponse createCardResponse = cardManagementService.createCard(cardRequest);
        return new ResponseEntity<>(createCardResponse, HttpStatus.CREATED);
    }

    @PutMapping(value = "/{token}/renewcard/")
    @ApiOperation("Card Renewal")
    public ResponseEntity<Response> renewCard(
            @PathVariable String token,
            @RequestBody CardRenewRequest cardRenewRequest) {
        Response response = cardManagementService.renewCard(cardRenewRequest, token);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{token}/cardbalance")
    @ApiOperation("Get Card Balance")
    public ResponseEntity<Response> cardBalance(@PathVariable String token) {
        Response response = cardManagementService.cardBalance(token);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
