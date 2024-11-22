package com.coralpay.jcard.service;

import com.coralpay.jcard.constants.ResponseCode;
import com.coralpay.jcard.dto.request.CardRenewRequest;
import com.coralpay.jcard.dto.request.CardResetPinRequest;
import com.coralpay.jcard.dto.request.CreateCardRequest;
import com.coralpay.jcard.dto.response.CardBalanceResponse;
import com.coralpay.jcard.dto.response.CreateCardResponse;
import com.coralpay.jcard.dto.response.Response;
import com.coralpay.jcard.util.LoggerUtility;
import com.coralpay.jcard.util.RestClient;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CardManagementService {

    private final RestClient restClient;

    @Value("${create.card.url}")
    private String cardApiUrl;

    @Value("${activate.card.url}")
    private String activateCardUrl;

    @Value("${card.renew.url}")
    private String renewCardUrl;

    @Value("${card.reset.pin.url}")
    private String resetPinUrl;

    @Value("${card.balance.url}")
    private String cardBalanceUrl;


    public CreateCardResponse createCard(CreateCardRequest request) {
        if (request.getBin() == null || request.getBin().isEmpty()) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Bin is required");
        }
        if (!request.getBin().matches("^[0-9]{8}$")) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Bin must be an 8-digit number");
        }
        if (request.getCardHolder() == null || request.getCardHolder().isEmpty()) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Card holder is required");
        }
        if (request.getCardProduct() == null || request.getCardProduct().isEmpty()) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Card Product is required");
        }
        if (!request.getServiceCode().matches("^[0-9]{3}$")) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Service Code must be a 3-digit number");
        }
        if (request.getExpiration() == null || request.getExpiration().isEmpty()) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Expiration date is required");
        }
        if (!request.getExpiration().matches("^([0-9]{4}(0[0-9]|1[0-2]))$")) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Expiration date must be in the format MMYY");
        }

        try {
            LoggerUtility.logInfo("CardManagementService", "Sending request to create card: " + request);

            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");

            CreateCardResponse response = restClient.defaultPost(cardApiUrl, request, headers, CreateCardResponse.class);

            if (response != null && response.getResponseCode().equals(ResponseCode.SUCCESSFUL)) {
                LoggerUtility.logInfo("CardManagementService", "Card creation response: " + response);
                return response;
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed card creation response: " + response);
                return CreateCardResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to create card: Unexpected response");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while creating card: " + e.getMessage());
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to create card: " + e.getMessage());
        }
    }

    public Response activateCard(String token) {
        if (token == null || token.isEmpty()) {
            return new Response("ResponseCode.BAD_REQUEST", "Card Token is required");
        }

        try {
            String url = String.format(activateCardUrl, token);
            LoggerUtility.logInfo("CardManagementService", "Activating card with token: " + token);

            Object requestPayload = null;
            Response response = restClient.defaultPut(url, requestPayload, new HashMap<>(), Response.class);

            if (response != null && response.getCode() != null && response.getCode().equals("200")) {
                LoggerUtility.logInfo("CardManagementService", "Card activated successfully: " + response);
                return new Response("ResponseCode.SUCCESSFUL", "Card activated successfully");
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to activate card: " + response);
                return new Response("ResponseCode.FAILED", "Failed to activate card: Unexpected response");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while activating card: " + e.getMessage());
            return new Response("ResponseCode.FAILED", "Failed to activate card: " + e.getMessage());
        }
    }

    public Response renewCard(CardRenewRequest request, String token) {
        if (request.getRenewReason() == null || request.getRenewReason().isEmpty()) {
            return new Response("ResponseCode.BAD_REQUEST", "Renew reason is required");
        }

        try {
            String url = String.format(renewCardUrl, token);

            JSONObject requestBody = new JSONObject();
            requestBody.put("renewReason", request.getRenewReason());

            LoggerUtility.logInfo("CardManagementService", "Renewing card with token: " + token + " and reason: " + request.getRenewReason());

            Map<String, String> headers = new HashMap<>();

            Response response = restClient.defaultPut(url, requestBody.toString(), headers, Response.class);

            if (response != null && response.getCode() != null && response.getCode().equals("200")) {
                LoggerUtility.logInfo("CardManagementService", "Card renewed successfully: " + response);
                return new Response("ResponseCode.SUCCESSFUL", "Card renewed successfully");
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to renew card: " + response);
                return new Response("ResponseCode.FAILED", "Failed to renew card");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while renewing card: " + e.getMessage());
            return new Response("ResponseCode.FAILED", "Failed to renew card: " + e.getMessage());
        }
    }

    public Response resetPin(CardResetPinRequest request, String token) {
        if (request.getPin() == null || request.getPin().isEmpty()) {
            return new Response("ResponseCode.BAD_REQUEST", "Pin is required");
        }

        try {
            String url = String.format(resetPinUrl, token);

            JSONObject requestBody = new JSONObject();
            requestBody.put("pin", request.getPin());

            LoggerUtility.logInfo("CardManagementService", "Resetting pin for token: " + token);
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");

            Response response = restClient.defaultPut(url, requestBody.toString(), headers, Response.class);

            if (response != null && response.getCode() != null && response.getCode().equals("200")) {
                LoggerUtility.logInfo("CardManagementService", "Pin reset successful: " + response);
                return new Response("ResponseCode.SUCCESSFUL", "Pin reset successful");
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to reset pin: " + response);
                return new Response("ResponseCode.FAILED", "Failed to reset pin");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while resetting pin: " + e.getMessage());
            return new Response("ResponseCode.FAILED", "Failed to reset pin: " + e.getMessage());
        }
    }


    public Response cardBalance(String token) {
        if (token == null || token.isEmpty()) {
            return new Response("ResponseCode.BAD_REQUEST", "Card Token is required");
        }

        try {
            String url = String.format(cardBalanceUrl, token);

            LoggerUtility.logInfo("CardManagementService", "Fetching balance for card token: " + token);

            Map<String, String> headers = new HashMap<>();

            CardBalanceResponse apiResponse = restClient.get(url, CardBalanceResponse.class);

            if (apiResponse != null) {
                LoggerUtility.logInfo("CardManagementService", "Balance retrieved successfully: " + apiResponse);
                return new Response("ResponseCode.SUCCESSFUL", "Card balance retrieved successfully", apiResponse);
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to retrieve card balance: Response was null");
                return new Response("ResponseCode.FAILED", "Failed to retrieve card balance");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while fetching card balance: " + e.getMessage());
            return new Response("ResponseCode.FAILED", "Failed to retrieve card balance: " + e.getMessage());
        }
    }
}
