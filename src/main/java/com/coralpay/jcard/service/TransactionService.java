package com.coralpay.jcard.service;

import com.coralpay.jcard.dto.request.TransactionRequest;
import com.coralpay.jcard.dto.response.TransactionResponse;
import com.coralpay.jcard.exception.AbstractException;
import com.coralpay.jcard.model.FinancialInstitution;
import com.coralpay.jcard.model.TransactionRecord;
import com.coralpay.jcard.repository.TransactionRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final FinancialInstitutionService financialInstitutionService;
    private final RestTemplate restTemplate;
    private final TransactionRecordRepository transactionRecordRepository;
    private final ModelMapper modelMapper;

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
                throw new AbstractException("Financial institution not found or missing webhook URL for BIN: " + bin);
            }

            // Send the transaction to the bank via the webhook URL
            String webhookUrl = financialInstitution.getWebhookUrl();
            return sendTransactionToBank(webhookUrl, transactionRequest);

        } catch (Exception e) {
            log.error("Error processing transaction: {}", e.getMessage(), e);
            throw new AbstractException("Error processing transaction: " + e.getMessage());
        }
    }

    private TransactionResponse sendTransactionToBank(String webhookUrl, TransactionRequest request) {
        try {
            // Send POST request to the bank and capture the response
            TransactionResponse transactionResponse = restTemplate.postForObject(webhookUrl, request, TransactionResponse.class);

            if (transactionResponse == null) {
                log.error("Received null response from bank at webhook URL: {}", webhookUrl);
                throw new AbstractException("Received null response from bank");
            }

            return transactionResponse;

        } catch (Exception e) {
            log.error("Error sending transaction to bank at webhook URL {}: {}", webhookUrl, e.getMessage(), e);
            throw new AbstractException("Error sending transaction to bank: " + e.getMessage());
        }
    }
}
