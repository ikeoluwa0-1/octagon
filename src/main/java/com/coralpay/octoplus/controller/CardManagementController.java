package com.coralpay.octoplus.controller;

import com.coralpay.octoplus.dto.request.*;
import com.coralpay.octoplus.dto.response.*;
import com.coralpay.octoplus.service.CardManagementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.LocalTime;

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
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endEmbossingDate,

            @RequestParam(value = "limit", required = false, defaultValue = "10") Long limit,
            @RequestParam(value = "offset", required = false, defaultValue = "0") Long offset
    ) {
        GetCardsRequest getCardsRequest = new GetCardsRequest();
        LocalDateTime endNewDate = endEmbossingDate.with(LocalTime.MAX);
        getCardsRequest.setStartEmbossingDate(startEmbossingDate);
        getCardsRequest.setEndEmbossingDate(endNewDate);
        getCardsRequest.setLimit(limit);
        getCardsRequest.setOffset(offset);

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

    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
    @PostMapping(value = "/uploadcardfile")
    @ApiOperation("Upload Card File")
    public ResponseEntity<CardUploadResponse> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam Long institutionId) {
        CardUploadResponse response = cardManagementService.uploadFile(file, institutionId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
    @GetMapping(value = "/getprocessedfile")
    @ApiOperation("Processed Card File List")
    public ResponseEntity<?> searchProcessedFiles(@RequestParam Long institutionId,
                                                  @RequestParam(defaultValue = "0") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        Response response = cardManagementService.searchProcessedFiles(institutionId, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
    @GetMapping("/downloadprocessedfile")
    @ApiOperation("Download Processed Card File")
    public ResponseEntity<InputStreamResource> downloadProcessedFile(@RequestParam String fileName) {
        return cardManagementService.downloadProcessedFile(fileName);
    }

    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
    @GetMapping(value = "/getunprocessedfile")
    @ApiOperation("Unprocessed Card File List")
    public ResponseEntity<?> searchUnprocessedFiles(@RequestParam Long institutionId,
                                                                   @RequestParam(defaultValue = "0") Integer page,
                                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        Response response = cardManagementService.searchUnprocessedFiles(institutionId, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
    @GetMapping("/downloadunprocessedfile")
    @ApiOperation("Download Unprocessed Card File")
    public ResponseEntity<InputStreamResource> downloadUnprocessedFile(@RequestParam String fileName) {
        return cardManagementService.downloadUnprocessedFile(fileName);
    }

    @PreAuthorize("hasAnyAuthority('INSTITUTION_ADMIN', 'INSTITUTION_USER', 'SUPER_ADMIN', 'API_USER')")
    @GetMapping(value = "/getCardState/{token}")
    @ApiOperation("Get Card State")
    public ResponseEntity<CardStatusResponse> cardState(@PathVariable String token) {
        CardStatusResponse response = cardManagementService.cardState(token);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
