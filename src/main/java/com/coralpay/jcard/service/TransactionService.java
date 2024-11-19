//package com.coralpay.jcard.service;
//
//import com.coralpay.jcard.dto.request.TransactionRequest;
//import com.coralpay.jcard.dto.response.TransactionResponse;
//import com.coralpay.jcard.model.FinancialInstitution;
//import com.coralpay.jcard.model.TransactionRecord;
//import com.coralpay.jcard.repository.TransactionRecordRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.modelmapper.ModelMapper;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class TransactionService {
//
//    private final FinancialInstitutionService financialInstitutionService;
//    private final RestTemplate restTemplate;
//    private final TransactionRecordRepository transactionRecordRepository;
//    private final ModelMapper modelMapper;
//    private final WebhookMockService webhookMockService;
//
//    public TransactionResponse processTransaction(TransactionRequest transactionRequest) {
//        try {
//            // Map the transaction request to a TransactionRecord entity and save it
//            TransactionRecord transaction = modelMapper.map(transactionRequest, TransactionRecord.class);
//            transactionRecordRepository.save(transaction);
//
//            // Extract the BIN (first 6 digits of the card number) from the card number
//            String bin = transactionRequest.getCardNo().substring(0, 6);
//
//            // Retrieve the Financial Institution details using the BIN
//            FinancialInstitution financialInstitution = financialInstitutionService.getFinancialInstitutionByBin(bin);
//
//            // Validate that the financial institution and its webhook URL exist
//            if (financialInstitution == null || financialInstitution.getWebhookUrl() == null) {
//                log.error("Financial institution not found or missing webhook URL for BIN: {}", bin);
//                throw new RuntimeException("Financial institution not found or missing webhook URL for BIN: " + bin);
//            }
//
//            // Send the transaction to the bank via the webhook URL
//            String webhookUrl = financialInstitution.getWebhookUrl();
//            return sendTransactionToBank(webhookUrl, transactionRequest);
//
//        } catch (Exception e) {
//            log.error("Error processing transaction: {}", e.getMessage(), e);
//            throw new RuntimeException("Error processing transaction: " + e.getMessage(), e);
//        }
//    }
//
//    private TransactionResponse sendTransactionToBank(String webhookUrl, TransactionRequest request) {
//        try {
//            // Send POST request to the bank and capture the response
//            TransactionResponse transactionResponse = restTemplate.postForObject(webhookUrl, request, TransactionResponse.class);
//
//            if (transactionResponse == null) {
//                log.error("Received null response from bank at webhook URL: {}", webhookUrl);
//                throw new RuntimeException("Received null response from bank");
//            }
//
//            return transactionResponse;
//
//        } catch (Exception e) {
//            log.error("Error sending transaction to bank at webhook URL {}: {}", webhookUrl, e.getMessage(), e);
//            throw new RuntimeException("Error sending transaction to bank: " + e.getMessage(), e);
//        }
//    }
//
//
//    private void sendTransactionToBank(){
//        TransactionRequest transactionRequest = new TransactionRequest();
//
//        String webhookUrl = "https://banknetwork.com/webhook";
//        TransactionResponse response = sendTransactionToBank(webhookUrl, transactionRequest);
//    }
//
//    private TransactionResponse mockedWebhookCall(String webhookUrl, TransactionRequest request) {
//        String mockedResponse = "00";
//        TransactionResponse response = webhookMockService.mockedResponse(mockedResponse, request);
//
//        return response;
//    }
//}


package com.coralpay.jcard.service;

import com.coralpay.jcard.dto.request.TransactionRequest;
import com.coralpay.jcard.dto.response.BalanceDto;
import com.coralpay.jcard.dto.response.TransactionResponse;
import com.coralpay.jcard.model.FinancialInstitution;
import com.coralpay.jcard.model.TransactionRecord;
import com.coralpay.jcard.repository.TransactionRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

@Slf4j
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
        try {
            // Map the transaction request to a TransactionRecord entity and save it
            TransactionRecord transaction = modelMapper.map(transactionRequest, TransactionRecord.class);
            transactionRecordRepository.save(transaction);

            // Extract the BIN (first 6 digits of the card number) from the card number
            String bin = transactionRequest.getCardNo().substring(0, 6);

            // Retrieve the Financial Institution details using the BIN
            FinancialInstitution financialInstitution = financialInstitutionService.getFinancialInstitutionByBin(bin);

            // Validate that the financial institution and its webhook URL exist
            if (financialInstitution == null || financialInstitution.getWebhookUrl() == null) {
                log.error("Financial institution not found or missing webhook URL for BIN: {}", bin);
                throw new RuntimeException("Financial institution not found or missing webhook URL for BIN: " + bin);
            }

            // Send the transaction to the bank via the webhook URL
            String webhookUrl = financialInstitution.getWebhookUrl();
            TransactionResponse response = sendTransactionToBank(webhookUrl, transactionRequest);

            return response;

        } catch (Exception e) {
            log.error("Error processing transaction: {}", e.getMessage(), e);
            throw new RuntimeException("Error processing transaction: " + e.getMessage(), e);
        }
    }

    // Sends the transaction to the bank via the provided webhook URL
    private TransactionResponse sendTransactionToBank(String webhookUrl, TransactionRequest request) {
        try {
            if (useMockResponse) {
                return sendTransactionToBankMock(request);
            }

            // Send POST request to the bank and capture the response
            TransactionResponse transactionResponse = restTemplate.postForObject(webhookUrl, request, TransactionResponse.class);

            if (transactionResponse == null) {
                log.error("Received null response from bank at webhook URL: {}", webhookUrl);
                throw new RuntimeException("Received null response from bank");
            }

            return transactionResponse;

        } catch (Exception e) {
            log.error("Error sending transaction to bank at webhook URL {}: {}", webhookUrl, e.getMessage(), e);
            throw new RuntimeException("Error sending transaction to bank: " + e.getMessage(), e);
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
}
