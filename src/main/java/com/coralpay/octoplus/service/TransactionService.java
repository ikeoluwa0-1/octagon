package com.coralpay.octoplus.service;

import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.TransactionRequest;
import com.coralpay.octoplus.dto.response.BalanceDto;
import com.coralpay.octoplus.dto.response.TransactionResponse;
import com.coralpay.octoplus.model.FinancialInstitution;
import com.coralpay.octoplus.model.TransactionRecord;
import com.coralpay.octoplus.repository.TransactionRecordRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;


@Service
@RequiredArgsConstructor
public class TransactionService {

    private final FinancialInstitutionService financialInstitutionService;
    private final RestTemplate restTemplate;
    private final TransactionRecordRepository transactionRecordRepository;
    private final ModelMapper modelMapper;

    @Value("${use.mocked.response}")
    private boolean useMockResponse;

    public TransactionResponse processTransaction(TransactionRequest transactionRequest) {
        TransactionResponse transactionResponse;
        transactionResponse = validateProcessTransaction(transactionRequest);
        if(transactionResponse != null) {
            return transactionResponse;
        }
        try {
            handleDateTimeFields(transactionRequest);
            // Map the transaction request to a TransactionRecord entity and save it
            TransactionRecord transaction = modelMapper.map(transactionRequest, TransactionRecord.class);
            transactionRecordRepository.save(transaction);

            // Extract the BIN (first 8 digits of the card number) from the card number
            String bin = transactionRequest.getCardNo().substring(0, 8);

            // Retrieve the Financial Institution details using the BIN
            FinancialInstitution financialInstitution = financialInstitutionService.getFinancialInstitutionByBin(bin);

            // Validate that the financial institution and its webhook URL exist
            if (financialInstitution == null || financialInstitution.getWebhookUrl() == null) {
                LoggerUtility.logInfo("processTransaction", "Financial institution not found or missing webhook URL for BIN: " + bin);
                return TransactionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Financial institution not found or missing webhook URL for BIN: " + bin);
            }

            // Send the transaction to the bank via the webhook URL
            String webhookUrl = financialInstitution.getWebhookUrl();
            TransactionResponse response = sendTransactionToBank(webhookUrl, transactionRequest);

            return response;

        } catch (Exception e) {
            LoggerUtility.logError("processTransaction", "Error processing transaction: " + e.getMessage() + e);
            return TransactionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error processing transaction: " + e.getMessage());
        }
    }

    private void handleDateTimeFields(TransactionRequest transactionRequest) {

        if (transactionRequest.getLocalDate() != null && !transactionRequest.getLocalDate().isEmpty()) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZ");
            OffsetDateTime parsedLocalDateTime = OffsetDateTime.parse(transactionRequest.getLocalDate(), formatter);
            transactionRequest.setLocalDate(parsedLocalDateTime.toString());
        } else {
            transactionRequest.setLocalDate(OffsetDateTime.now().toString());
        }

        if (transactionRequest.getCaptureDate() != null && !transactionRequest.getCaptureDate().isEmpty()) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZ");
            OffsetDateTime parsedCaptureDateTime = OffsetDateTime.parse(transactionRequest.getCaptureDate(), formatter);
            transactionRequest.setCaptureDate(parsedCaptureDateTime.toString());
        } else {
            transactionRequest.setCaptureDate(OffsetDateTime.now().toString());
        }
    }

    private TransactionResponse sendTransactionToBank(String webhookUrl, TransactionRequest request) {
        try {
            if (useMockResponse) {
                return sendTransactionToBankMock(request);
            }

            // Log the request being sent
            LoggerUtility.logInfo("sendTransactionToBank", "Sending transaction to bank. URL: " + webhookUrl + ", Request: " + request);

            // Capture the raw response as a String
            ResponseEntity<String> rawResponse = restTemplate.postForEntity(webhookUrl, request, String.class);

            // Log the raw response body
            LoggerUtility.logInfo("sendTransactionToBank", "Raw response from bank: " + rawResponse.getBody());

            // Convert the raw response to the expected TransactionResponse object
            ObjectMapper objectMapper = new ObjectMapper();
            TransactionResponse transactionResponse = objectMapper.readValue(rawResponse.getBody(), TransactionResponse.class);

            if (transactionResponse == null) {
                LoggerUtility.logError("sendTransactionToBank", "Received null response from bank at webhook URL: " + webhookUrl);
                return TransactionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Received null response from bank");
            }

            return transactionResponse;

        } catch (Exception e) {
            LoggerUtility.logError("sendTransactionToBank", "Error sending transaction to bank at webhook URL: " + webhookUrl + ". Error: " + e.getMessage());
            return TransactionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending transaction to bank: " + e.getMessage());
        }
    }


    private TransactionResponse sendTransactionToBankMock(TransactionRequest request) {
        TransactionResponse response = new TransactionResponse();

        String currency = request.getTransactionCurrency();
        BigDecimal requestAmount = request.getTransactionAmount();
        String approvalCode = String.format("%06d", (int) (Math.random() * 1_000_000));
        BigDecimal approvalAmount = new BigDecimal(String.valueOf(requestAmount)).add(BigDecimal.valueOf(200));

        BalanceDto balanceDto = new BalanceDto();
        balanceDto.setCurrency(currency);
        balanceDto.setAmount(BigDecimal.valueOf(100000));

        response.setResponseCode("0000");
        response.setResponseMessage("success");
        response.setAvailableBalance(balanceDto);
        response.setLedgerBalance(balanceDto);
        response.setSuccess(true);
        response.setApprovalCode(approvalCode);
        response.setApprovalAmount(approvalAmount);

        return response;
    }

    private TransactionResponse validateProcessTransaction(TransactionRequest request) {
        if (request == null) {
            LoggerUtility.logInfo("processTransaction", "Request cannot be null");
            return TransactionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Request cannot be null");
        }

        if (request.getTransactionAmount() == null || request.getTransactionAmount().compareTo(BigDecimal.ZERO) <= 0) {
            LoggerUtility.logInfo("processTransaction", "Transaction Amount must be greater than zero " + request.getTransactionAmount());
            return TransactionResponse.fromCodeAndDescription(ResponseCode.INVALID_AMOUNT, "Transaction Amount must be greater than zero ");
        }

        if (request.getTransactionCurrency() == null || request.getTransactionCurrency().isEmpty()) {
            LoggerUtility.logInfo("processTransaction", "Transaction Currency cannot be empty " + request.getTransactionCurrency());
            return TransactionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Transaction Currency cannot be empty ");
        }

        if (request.getCardNo() == null || request.getCardNo().length() < 16 || request.getCardNo().length() > 19) {
            LoggerUtility.logInfo("processTransaction", "Card number must be between 16 and 19 digits long: " + request.getCardNo());
            return TransactionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card number must be between 16 and 19 digits long");
        }

        if (request.getStan() == null || request.getStan().isEmpty()) {
            LoggerUtility.logInfo("processTransaction", "STAN cannot be null or empty" + request.getStan());
            return TransactionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "STAN cannot be null or empty");
        }
        return null;
    }
}
