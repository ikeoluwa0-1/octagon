package com.coralpay.jcard.controller;

import com.coralpay.jcard.dto.request.CardRenewRequest;
import com.coralpay.jcard.dto.request.CardResetPinRequest;
import com.coralpay.jcard.dto.request.CreateCardRequest;
import com.coralpay.jcard.dto.request.UpdateStatusRequest;
import com.coralpay.jcard.dto.response.CardBalanceResponse;
import com.coralpay.jcard.dto.response.CardUpdateResponse;
import com.coralpay.jcard.dto.response.CreateCardResponse;
import com.coralpay.jcard.dto.response.GetCardsResponse;
import com.coralpay.jcard.service.CardManagementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
@Api(tags = "Card Management")
public class CardManagementController {

    private final CardManagementService cardManagementService;

    @PutMapping(value = "/activatecard/{token}")
    @ApiOperation("Activate Card")
    public ResponseEntity<CardUpdateResponse> activateCard(@PathVariable String token) {
        CardUpdateResponse response = cardManagementService.activateCard(token);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping(value = "/resetcardpin/{token}")
    @ApiOperation("Card PIN Reset")
    public ResponseEntity<CardUpdateResponse> resetPin(@PathVariable String token, @RequestBody CardResetPinRequest request) {
        CardUpdateResponse response = cardManagementService.resetPin(token, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/createcard")
    @ApiOperation("Create Card")
    public ResponseEntity<CreateCardResponse> createCard(@RequestBody CreateCardRequest cardRequest) {
        CreateCardResponse createCardResponse = cardManagementService.createCard(cardRequest);
        return new ResponseEntity<>(createCardResponse, HttpStatus.CREATED);
    }

    @PutMapping(value = "/renewcard/{token}")
    @ApiOperation("Card Renewal")
    public ResponseEntity<CardUpdateResponse> renewCard(@PathVariable String token, @RequestBody CardRenewRequest cardRenewRequest) {
        CardUpdateResponse response = cardManagementService.renewCard(token, cardRenewRequest);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // out of scope
    //@GetMapping(value = "/cardbalance/{token}")
    //@ApiOperation("Get Card Balance")
    public ResponseEntity<CardBalanceResponse> getCardBalance(@PathVariable String token) {
        CardBalanceResponse response = cardManagementService.cardBalance(token);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(value = "/cardslist")
    @ApiOperation("Get All Cards")
    public ResponseEntity<GetCardsResponse> listCards() {
        GetCardsResponse getCardsResponse = cardManagementService.getAllCards();
        if (getCardsResponse != null && getCardsResponse.getData() != null) {
            return new ResponseEntity<>(getCardsResponse, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping(value = "/updatestate/{token}")
    @ApiOperation("Update Card State")
    public ResponseEntity<CardUpdateResponse> updateState(@PathVariable String token, @RequestBody UpdateStatusRequest request) {
        CardUpdateResponse response = cardManagementService.updateState(token, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
