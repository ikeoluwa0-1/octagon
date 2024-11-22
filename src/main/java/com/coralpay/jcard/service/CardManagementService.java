package com.coralpay.jcard.service;

import com.coralpay.jcard.constants.ResponseCode;
import com.coralpay.jcard.dto.request.*;
import com.coralpay.jcard.dto.response.CardBalanceResponse;
import com.coralpay.jcard.dto.response.CreateCardResponse;
import com.coralpay.jcard.dto.response.GetCardsResponse;
import com.coralpay.jcard.dto.response.Response;
import com.coralpay.jcard.util.LoggerUtility;
import com.coralpay.jcard.util.RestClient;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    @Value("${get.all.cards.url}")
    private String getAllCardsUrl;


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
            ActivateCardRequest requestPayload = new ActivateCardRequest(token);
            LoggerUtility.logInfo("CardManagementService", "Activating card with token in request body");

            Response response = restClient.defaultPut(activateCardUrl, requestPayload, new HashMap<>(), Response.class);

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


    public Response renewCard(CardRenewRequest request) {
        if (request.getRenewReason() == null || request.getRenewReason().isEmpty()) {
            return new Response("ResponseCode.BAD_REQUEST", "Renew reason is required");
        }

        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("renewReason", request.getRenewReason());
            requestBody.put("token", request.getToken());

            LoggerUtility.logInfo("CardManagementService",
                    "Renewing card with token: " + request.getToken() + " and reason: " + request.getRenewReason());

            Map<String, String> headers = new HashMap<>();

            Response response = restClient.defaultPut(renewCardUrl, requestBody.toString(), headers, Response.class);

            if (response != null && response.getCode() != null && response.getCode().equals("200")) {
                LoggerUtility.logInfo("CardManagementService", "Card renewed successfully: " + response);
                return new Response("ResponseCode.SUCCESSFUL", "Card renewed successfully");
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to renew card: " + response);
                return new Response("ResponseCode.FAILED", "Failed to renew card");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService",
                    "Error encountered while renewing card: " + e.getMessage());
            return new Response("ResponseCode.FAILED", "Failed to renew card: " + e.getMessage());
        }
    }


    public Response resetPin(CardResetPinRequest request) {
        if (request.getToken() == null || request.getToken().isEmpty()) {
            return new Response("ResponseCode.BAD_REQUEST", "Card Token is required");
        }

        try {
            String token = request.getToken();
            String url = String.format(resetPinUrl, token);

            JSONObject requestBody = new JSONObject();
            requestBody.put("newPin", request.getPin());

            LoggerUtility.logInfo("CardManagementService", "Resetting PIN for card token: " + token);

            Map<String, String> headers = new HashMap<>();

            Response apiResponse = restClient.defaultPut(url, requestBody.toString(), headers, Response.class);

            if (apiResponse != null && "200".equals(apiResponse.getCode())) {
                LoggerUtility.logInfo("CardManagementService", "PIN reset successfully: " + apiResponse);
                return new Response("ResponseCode.SUCCESSFUL", "Card PIN reset successfully");
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to reset PIN: " + apiResponse);
                return new Response("ResponseCode.FAILED", "Failed to reset card PIN");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while resetting card PIN: " + e.getMessage());
            return new Response("ResponseCode.FAILED", "Failed to reset card PIN: " + e.getMessage());
        }
    }


    public Response cardBalance(CardBalanceRequest request) {
        if (request == null || request.getToken() == null || request.getToken().isEmpty()) {
            return new Response("ResponseCode.BAD_REQUEST", "Card Token is required");
        }

        try {
            String token = request.getToken();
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

    public GetCardsResponse getAllCards() {
        String url = getAllCardsUrl;
        Map<String, String> headers = new HashMap<>();

        try {
            LoggerUtility.logInfo("CardManagementService", "Fetching all cards");

            String response = restClient.defaultGet(url, headers, String.class);

            if (response != null && !response.isEmpty()) {
                LoggerUtility.logInfo("CardManagementService", "Cards retrieved successfully: " + response);

                ObjectMapper objectMapper = new ObjectMapper();
                GetCardsResponse getCardsResponse = objectMapper.readValue(response, GetCardsResponse.class);

                if (getCardsResponse != null && getCardsResponse.getData() != null) {
                    return getCardsResponse;
                } else {
                    LoggerUtility.logInfo("CardManagementService", "Failed to retrieve cards: No data in response");
                    return new GetCardsResponse();
                }
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to retrieve cards: Response was null or empty");
                return new GetCardsResponse();
            }
        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while fetching all cards: " + e.getMessage());
            return new GetCardsResponse();
        }
    }
}

