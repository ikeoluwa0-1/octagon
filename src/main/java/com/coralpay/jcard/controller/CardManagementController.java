package com.coralpay.jcard.controller;

import com.coralpay.jcard.dto.request.CreateCardRequest;
import com.coralpay.jcard.dto.response.CreateCardResponse;
import com.coralpay.jcard.service.CardManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@RequiredArgsConstructor
public class CardManagementController {

    private final CardManagementService cardManagementService;

    @PutMapping("/activate-card")
    public ResponseEntity<String> activateCard(@RequestParam String token) throws Exception {
        return cardManagementService.activateCard(token);
    }

    @PutMapping("/renew-card")
    public ResponseEntity<String> renewCard(@RequestParam String token, @RequestParam String renewReason) throws Exception {
        return cardManagementService.renewCard(token, renewReason);
    }

    @PutMapping("/reset-pin")
    public ResponseEntity<String> resetPin(@RequestParam String token, @RequestParam String pin) throws Exception {
        return cardManagementService.resetPin(token, pin);
    }

    @PostMapping("/create-card")
    public CreateCardResponse createCard(@RequestBody CreateCardRequest cardRequest) throws Exception {
        return cardManagementService.createCard(cardRequest);
    }
}
