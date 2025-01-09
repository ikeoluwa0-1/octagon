package com.coralpay.octoplus.service;

import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.TransactionRequest;
import com.coralpay.octoplus.dto.response.BalanceDto;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.dto.response.TransactionResponse;
import com.coralpay.octoplus.enums.AccountType;
import com.coralpay.octoplus.enums.EventType;
import com.coralpay.octoplus.enums.Status;
import com.coralpay.octoplus.model.FinancialInstitution;
import com.coralpay.octoplus.model.TransactionRecord;
import com.coralpay.octoplus.repository.TransactionRecordRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;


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
        TransactionResponse transactionResponse = validateProcessTransaction(transactionRequest);
        if (transactionResponse != null) {
            return transactionResponse;
        }
        try {
            handleDateTimeFields(transactionRequest);

            // Extract the BIN (first 8 digits of the card number) from the card number
            String bin = transactionRequest.getCardNo().substring(0, 8);

            // Retrieve the Financial Institution details using the BIN
            FinancialInstitution financialInstitution = financialInstitutionService.getFinancialInstitutionByBin(bin);
            TransactionRecord existRrn = transactionRecordRepository.findByRrn(transactionRequest.getRrn()).orElse(null);
            if(existRrn != null) {
                return TransactionResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_ENTITY, "Duplicate RRN");
            }

            // Validate that the financial institution and its webhook URL exist
            //seperate conditions
            if (financialInstitution == null || financialInstitution.getWebhookUrl() == null) {
                LoggerUtility.logInfo("processTransaction", "Missing financial institution or webhook URL for BIN: " + bin);
                return TransactionResponse.fromCodeAndDescription(
                        ResponseCode.GENERAL_ERROR, "Missing financial institution or webhook URL for BIN: " + bin);
            }

            // Map the transaction request to a TransactionRecord entity
            TransactionRecord transaction = modelMapper.map(transactionRequest, TransactionRecord.class);
            transaction.setInstitutionId(financialInstitution.getId());
            transaction.setStatus(Status.PENDING);

            // Save the initial transaction record
            transactionRecordRepository.save(transaction);

            // Send transaction to the bank via webhook url
            String webhookUrl = financialInstitution.getWebhookUrl();
            TransactionResponse response = sendTransactionToBank(webhookUrl, transactionRequest);

            // Update the transaction record where RRN in the request matches the response
            transactionRecordRepository.findByRrn(response.getRrn()).ifPresent(existingTransaction -> {
                    if ("success".equalsIgnoreCase(response.getResponseMessage())) {
                    existingTransaction.setStatus(Status.SUCCESS);
                    } else {
                    existingTransaction.setStatus(Status.FAILED);
                    }
                    existingTransaction.setResponseCode(response.getResponseCode());
                    existingTransaction.setResponseMessage(response.getResponseMessage());
//                    existingTransaction.setStatus(response.getStatus());
                    existingTransaction.setStatus(response.isSuccess() ? Status.SUCCESS : Status.FAILED);
                transactionRecordRepository.save(existingTransaction);
            });
            return response;

        } catch (Exception e) {
            LoggerUtility.logError("processTransaction", "Error processing transaction: " + e.getMessage());
            return TransactionResponse.fromCodeAndDescription(
                    ResponseCode.GENERAL_ERROR, "Error processing transaction: " + e.getMessage());
        }
    }


    public Response paginatedTransactionRecords(Long institutionId, AccountType accountType, String token, String cardNo, EventType eventType, String stan, Status status, String rrn, OffsetDateTime localDate, OffsetDateTime captureDate, int page, int pageSize) {
        Response response = new Response();

        LoggerUtility.logInfo("paginatedTransactionRecords", "Fetching Transaction Record list...");
        try {
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "id"));

            Page<TransactionRecord> pagedResult = transactionRecordRepository.searchTransactions(
                  institutionId, accountType, token, cardNo, eventType, stan, status, rrn, localDate, captureDate, pageable);

            LoggerUtility.logInfo("paginatedTransactionRecords", "Transaction Record size is: " + pagedResult.getTotalElements());
            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Transaction Records fetched successfully");
            response.setData(pagedResult.getContent());
        } catch (Exception ex) {
            LoggerUtility.logError("paginatedTransactionRecords", "Exception occurred: " + ex);
            response.setCode(ResponseCode.FAILED);
            response.setDescription("An error occurred while fetching transaction records.");
        }
        return response;
    }

    public Response paginatedTransactionRecordsByInstitution(Long institutionId, AccountType accountType, String token, String cardNo, EventType eventType, String stan, Status status, String rrn, OffsetDateTime localDate, OffsetDateTime captureDate, int page, int pageSize) {
        Response response = new Response();

        if (institutionId == null) {
            LoggerUtility.logInfo("paginatedTransactionRecordsByInstitution", "Bad Request. Missing key field: institutionId");
            return new Response(ResponseCode.MISSING_FIELDS, "institutionId is required");
        }

        LoggerUtility.logInfo("paginatedTransactionRecordsByInstitution", "Fetching Transaction Records for Institution ID: " + institutionId);
        try {
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "id"));

            Page<TransactionRecord> pagedResult = transactionRecordRepository.searchTransactions(
                    institutionId, accountType, token, cardNo, eventType, stan, status, rrn, localDate, captureDate, pageable);

            LoggerUtility.logInfo("paginatedTransactionRecordsByInstitution", "Transaction Record size is: " + pagedResult.getTotalElements());
            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Records fetched successfully");
            response.setData(pagedResult.getContent());
        } catch (Exception ex) {
            LoggerUtility.logError("paginatedTransactionRecordsByInstitution", "Exception occurred: " + ex);
            response.setCode(ResponseCode.FAILED);
            response.setDescription("An error occurred while fetching transactions.");
        }
        return response;
    }


    public Response getTransactionDetailsById(Long transactionId) {
        Response response = new Response();
        try {
            Optional<TransactionRecord> transactionRecord = transactionRecordRepository.findById(transactionId);
            if (transactionRecord.isPresent()) {
                response.setCode(ResponseCode.SUCCESSFUL);
                response.setDescription("Transaction record fetched successfully.");
                response.setData(transactionRecord.get());
            } else {
                response.setCode(ResponseCode.ORIGINAL_NOT_FOUND);
                response.setDescription("Transaction record not found.");
            }
        } catch (Exception ex) {
            response.setCode(ResponseCode.FAILED);
            response.setDescription("An error occurred while fetching the transaction record.");
        }
        return response;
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

        response.setRrn(request.getRrn());

        // Simulate success or failure based on request amount
        if (useMockResponse && requestAmount != null && requestAmount.compareTo(BigDecimal.valueOf(50000)) > 0) {
                response.setResponseCode("1817");
                response.setResponseMessage("Transaction failed: Usage Limit Reached");
                response.setSuccess(false);
        } else {
            response.setResponseCode("0000");
            response.setResponseMessage("success");
            response.setAvailableBalance(balanceDto);
            response.setLedgerBalance(balanceDto);
            response.setSuccess(true);
            response.setApprovalCode(approvalCode);
            response.setApprovalAmount(approvalAmount);
        }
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
