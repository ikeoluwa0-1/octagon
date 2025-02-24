package com.coralpay.octoplus.controller;

import com.coralpay.octoplus.dto.request.*;
import com.coralpay.octoplus.dto.response.CardBalanceResponse;
import com.coralpay.octoplus.dto.response.CardUpdateResponse;
import com.coralpay.octoplus.dto.response.CreateCardResponse;
import com.coralpay.octoplus.dto.response.GetCardsResponse;
import com.coralpay.octoplus.dto.request.CardRenewRequest;
import com.coralpay.octoplus.dto.request.CardResetPinRequest;
import com.coralpay.octoplus.dto.request.CreateCardRequest;
import com.coralpay.octoplus.dto.request.UpdateStatusRequest;
import com.coralpay.octoplus.dto.response.*;
import com.coralpay.octoplus.service.CardManagementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
@Api(tags = "Card")
public class CardManagementController {

    private final CardManagementService cardManagementService;

    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
    @PutMapping(value = "/activatecard/{token}")
    @ApiOperation("Activate Card")
    public ResponseEntity<CardUpdateResponse> activateCard(@PathVariable String token) {
        CardUpdateResponse response = cardManagementService.activateCard(token);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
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
        return new ResponseEntity<>(createCardResponse, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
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


    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
    @GetMapping(value = "/cardslist")
    @ApiOperation("Get All Cards")
    public ResponseEntity<GetCardsResponse> listCards(
            @RequestParam(value = "startEmbossingDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startEmbossingDate,
            @RequestParam(value = "endEmbossingDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endEmbossingDate) {

        GetCardsRequest getCardsRequest = new GetCardsRequest();
        getCardsRequest.setStartEmbossingDate(startEmbossingDate);
        getCardsRequest.setEndEmbossingDate(endEmbossingDate);

        GetCardsResponse getCardsResponse = cardManagementService.getAllCards(getCardsRequest);

        if (getCardsResponse != null && getCardsResponse.getData() != null) {
            return new ResponseEntity<>(getCardsResponse, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }


    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
    @PutMapping(value = "/updatestate/{token}")
    @ApiOperation("Update Card State")
    public ResponseEntity<CardUpdateResponse> updateState(@PathVariable String token, @RequestBody UpdateStatusRequest request) {
        CardUpdateResponse response = cardManagementService.updateState(token, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    //@PreAuthorize("hasAnyAuthority('CARD_UPLOAD')")
    @PostMapping(value = "/uploadcardfile")
    @ApiOperation("Upload Card File")
    public ResponseEntity<CardUploadResponse> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam Long institutionId) {
        CardUploadResponse response = cardManagementService.uploadFile(file, institutionId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
