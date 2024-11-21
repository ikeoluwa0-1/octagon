package com.coralpay.jcard.controller;

import com.coralpay.jcard.dto.request.TransactionRequest;
import com.coralpay.jcard.dto.response.TransactionResponse;
import com.coralpay.jcard.model.AuthData;
import com.coralpay.jcard.service.AuthService;
import com.coralpay.jcard.service.TransactionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("")
@Api(tags = "Jcard Proxy")
public class AuthController {

    private final TransactionService transactionService;
    private final AuthService authService;

    @PostMapping("/authenticate")
    @ApiOperation("Authenticate Transactions")
    public ResponseEntity<AuthData> generateToken(@RequestParam String clientId,
                                                  @RequestParam String clientSecret) {
        AuthData authData = authService.generateAuthToken(clientId, clientSecret);
                System.out.println("AuthData: " + authData);
        return new ResponseEntity<>(authData, HttpStatus.OK);
    }

    @PostMapping(value = "/transaction")
    @ApiOperation("Post Transactions")
    public ResponseEntity<TransactionResponse> processTransactionRequest(@RequestBody TransactionRequest transactionRequest) {
        TransactionResponse transactionResponse = transactionService.processTransaction(transactionRequest);
        return new ResponseEntity<>(transactionResponse, HttpStatus.OK);
    }
}
