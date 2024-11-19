package com.coralpay.jcard.controller;

import com.coralpay.jcard.dto.request.TransactionRequest;
import com.coralpay.jcard.dto.response.TransactionResponse;
import com.coralpay.jcard.model.AuthData;
import com.coralpay.jcard.service.AuthService;
import com.coralpay.jcard.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/authorization")
public class AuthController {

    @Autowired
    private final AuthService authService;

    @Autowired
    private final TransactionService transactionService;

    public AuthController(AuthService authService, TransactionService transactionService) {
        this.authService = authService;
        this.transactionService = transactionService;
    }

    @PostMapping("/token")
    public AuthData generateToken(@RequestParam String clientId,
                                  @RequestParam String clientSecret) {
        return authService.generateAuthToken(clientId, clientSecret);
    }

    @PostMapping(value = "/transaction")
    public ResponseEntity<TransactionResponse> processTransactionRequest(@RequestBody TransactionRequest transactionRequest) {
        TransactionResponse transactionResponse = transactionService.processTransaction(transactionRequest);
        return new ResponseEntity<>(transactionResponse, HttpStatus.OK);
    }
}
