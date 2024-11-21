package com.coralpay.jcard.controller;

import com.coralpay.jcard.constants.ResponseCode;
import com.coralpay.jcard.dto.request.TransactionRequest;
import com.coralpay.jcard.dto.response.TransactionResponse;
import com.coralpay.jcard.service.TransactionService;
import com.coralpay.jcard.util.LoggerUtility;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("")
@Api(tags = "Jcard Proxy")
public class JcardController {

    private final TransactionService transactionService;

    @Value("${jcard.auth.token}")
    private String expectedAuthToken;


    @PostMapping(value = "/transaction")
    @ApiOperation("Post Transactions")
    public ResponseEntity<TransactionResponse> processTransactionRequest(@RequestHeader(value = "Authorization", required = false) String authToken,
                                                                         @RequestBody TransactionRequest transactionRequest) {


        if (authToken == null || !authToken.equals(expectedAuthToken)) {
            LoggerUtility.logError("processTransactionRequest", "Failed JCard authentication attempt with token: " + authToken);
            return new ResponseEntity<>(
                    TransactionResponse.fromCodeAndDescription(ResponseCode.UNAUTHORIZED, "Invalid or Missing Authorization Token"),
                    HttpStatus.UNAUTHORIZED
            );
        }
        TransactionResponse transactionResponse = transactionService.processTransaction(transactionRequest);
        return new ResponseEntity<>(transactionResponse, HttpStatus.OK);
    }
}
