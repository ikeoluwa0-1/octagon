package com.coralpay.octoplus.controller;

import com.coralpay.octoplus.dto.request.TransactionRequest;
import com.coralpay.octoplus.dto.response.TransactionResponse;
import com.coralpay.octoplus.service.TransactionService;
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
public class JcardController {

    private final TransactionService transactionService;


    @PostMapping(value = "/transaction")
    @ApiOperation("Post Transactions")
    public ResponseEntity<TransactionResponse> processTransactionRequest(@RequestHeader(value = "Authorization", required = false) String authToken,
                                                                         @RequestBody TransactionRequest transactionRequest) {
        TransactionResponse transactionResponse = transactionService.processTransaction(transactionRequest, authToken);
        return new ResponseEntity<>(transactionResponse, HttpStatus.OK);
    }

}

