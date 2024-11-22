package com.coralpay.jcard.controller;

import com.coralpay.jcard.dto.request.*;
import com.coralpay.jcard.dto.response.CreateCardResponse;
import com.coralpay.jcard.dto.response.GetCardsResponse;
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
@RequestMapping("/api")
@Api(tags = "Card Management")
public class CardManagementController {

    private final CardManagementService cardManagementService;

    @PutMapping(value = "/activatecard")
    @ApiOperation("Activate Card")
    public ResponseEntity<Response> activateCard(@RequestBody ActivateCardRequest activateCardRequest) {
        Response response = cardManagementService.activateCard(activateCardRequest.getToken());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping(value = "/resetcardpin")
    @ApiOperation("Card PIN Reset")
    public ResponseEntity<Response> resetPin(@RequestBody CardResetPinRequest request) {
        Response response = cardManagementService.resetPin(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/createcard")
    @ApiOperation("Create Card")
    public ResponseEntity<CreateCardResponse> createCard(@RequestBody CreateCardRequest cardRequest) {
        CreateCardResponse createCardResponse = cardManagementService.createCard(cardRequest);
        return new ResponseEntity<>(createCardResponse, HttpStatus.CREATED);
    }

    @PutMapping(value = "/renewcard")
    @ApiOperation("Card Renewal")
    public ResponseEntity<Response> renewCard(@RequestBody CardRenewRequest cardRenewRequest) {
        Response response = cardManagementService.renewCard(cardRenewRequest);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping(value = "/cardbalance")
    @ApiOperation("Get Card Balance")
    public ResponseEntity<Response> getCardBalance(@RequestBody CardBalanceRequest cardBalanceRequest) {
        Response response = cardManagementService.cardBalance(cardBalanceRequest);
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
}
