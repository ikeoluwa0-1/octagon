package com.coralpay.jcard.service;

import com.coralpay.jcard.constants.ResponseCode;
import com.coralpay.jcard.dto.request.*;
import com.coralpay.jcard.dto.response.*;
import com.coralpay.jcard.util.LoggerUtility;
import com.coralpay.jcard.util.RestClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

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

    @Value("${update.card.state.url}")
    private String updateStateUrl;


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
            LoggerUtility.logInfo("CardManagementService", "Request body: {}" + request);
            LoggerUtility.logInfo("CardManagementService", "Sending request to create card: " + request);

            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            LoggerUtility.logInfo("CardManagementService","Request URL: {}" + cardApiUrl);


            CreateCardResponse response = restClient.defaultPost(cardApiUrl, request, headers, CreateCardResponse.class);
            LoggerUtility.logInfo("CardManagementService", "Response body: {}" + response);

            if (response == null) {
                response.setResponseCode(ResponseCode.SUCCESSFUL);
                response.setResponseMessage("Created Successfully");
                LoggerUtility.logInfo("CardManagementService", "Card creation response: " + response);
                return response;
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed card creation response: " + response);
                return CreateCardResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to create card: Unexpected response");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while creating card: " + e);
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to create card: " + e.getMessage());
        }
    }

    public CardUpdateResponse activateCard(String token) {
        if (token == null || token.isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Card Token is required");
        }

        try {
            String url = String.format(activateCardUrl, token); // Using token in URL path
            LoggerUtility.logInfo("CardManagementService", "Sending request to activate card: " + url);
            LoggerUtility.logInfo("CardManagementService", "Activating card with token: " + token);

            CardUpdateResponse response = restClient.defaultPut(url, null, new HashMap<>(), CardUpdateResponse.class);
            LoggerUtility.logInfo("CardManagementService", "Response body: {}" + response);

            if (response != null && ResponseCode.SUCCESSFUL.equals(response.getResponseCode())) {
                return response;
            } else {
                return CardUpdateResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to activate card: Unexpected response");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while activating card: " + e.getMessage());
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to activate card: " + e.getMessage());
        }
    }


    public CardUpdateResponse renewCard(String token, CardRenewRequest request) {
        if (request.getRenewReason() == null || request.getRenewReason().isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Renew reason is required");
        }

        if (token == null || token.isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Card Token is required");
        }

        try {
            LoggerUtility.logInfo("CardManagementService", "Request body: {}" + request);
            LoggerUtility.logInfo("CardManagementService", "Renewing card with token: " + token + " and reason: " + request.getRenewReason());

            JSONObject requestBody = new JSONObject();
            requestBody.put("renewReason", request.getRenewReason());

            String url = String.format(renewCardUrl, token);
            LoggerUtility.logInfo("CardManagementService", "Sending request to renew card: " + url);

            CardUpdateResponse response = restClient.defaultPut(url, requestBody.toString(), new HashMap<>(), CardUpdateResponse.class);

            LoggerUtility.logInfo("CardManagementService", "Request URL: " + url);

            if (response != null && ResponseCode.SUCCESSFUL.equals(response.getResponseCode())) {
                LoggerUtility.logInfo("CardManagementService", "Card renewed successfully: " + response);
                LoggerUtility.logInfo("CardManagementService", "Response body: {}" + response);
                return response;
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to renew card: " + response);
                return CardUpdateResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to renew card: Unexpected response");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while renewing card: " + e.getMessage());
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to renew card: " + e.getMessage());
        }
    }



    public CardUpdateResponse resetPin(String token, CardResetPinRequest request) {
        if (request.getPin() == null || request.getPin().isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "New PIN is required");
        }

        if (token == null || token.isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Card Token is required");
        }

        try {
            LoggerUtility.logInfo("CardManagementService", "Request body: {}" + request);
            LoggerUtility.logInfo("CardManagementService","Request URL: {}" + resetPinUrl);
            LoggerUtility.logInfo("CardManagementService", "Resetting card pin: " + token + " and pin: " + request.getPin());

            JSONObject requestBody = new JSONObject();
            requestBody.put("newPin", request.getPin());

            String url = String.format(resetPinUrl, token);
            LoggerUtility.logInfo("CardManagementService", "Resetting PIN for card token: "  + url);

            CardUpdateResponse response = restClient.defaultPut(url, requestBody.toString(), new HashMap<>(), CardUpdateResponse.class);
            LoggerUtility.logInfo("CardManagementService", "Response body: {}" + response);


            if (response != null && ResponseCode.SUCCESSFUL.equals(response.getResponseCode())) {
                LoggerUtility.logInfo("CardManagementService", "PIN reset successfully: " + response);
                return response;
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to reset PIN: " + response);
                return CardUpdateResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to reset card PIN: Unexpected response");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while resetting card PIN: " + e.getMessage());
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to reset card PIN: " + e.getMessage());
        }
    }


    public CardBalanceResponse cardBalance(String token) {
        if (token == null || token.isEmpty()) {
            return CardBalanceResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Card Token is required");
        }

        try {
            LoggerUtility.logInfo("CardManagementService", "Fetching balance for card token: " + token);

            String url = String.format(cardBalanceUrl, token);
            LoggerUtility.logInfo("CardManagementService", "Request URL: " + url);

            CardBalanceResponse response = restClient.get(url, CardBalanceResponse.class);
            LoggerUtility.logInfo("CardManagementService", "fetching response: " + response);

            if (response != null && ResponseCode.SUCCESSFUL.equals(response.getResponseCode())) {
                LoggerUtility.logInfo("CardManagementService", "Balance retrieved successfully: " + response);
                return response;
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to retrieve card balance: " + response);
                return CardBalanceResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to retrieve card balance: Unexpected response");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while fetching card balance: " + e.getMessage());
            return CardBalanceResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to retrieve card balance: " + e.getMessage());
        }
    }


    public GetCardsResponse getAllCards() {
        String url = getAllCardsUrl;
        LoggerUtility.logInfo("CardManagementService","Request URL: {}" + getAllCardsUrl);

        Map<String, String> headers = new HashMap<>();

        try {
            LoggerUtility.logInfo("CardManagementService", "Fetching all cards");

            String response = restClient.defaultGet(url, headers, String.class);
            LoggerUtility.logInfo("CardManagementService", "Response body: {}" + response);

            if (response != null && !response.isEmpty()) {
                LoggerUtility.logInfo("CardManagementService", "Cards retrieved successfully: " + response);

                ObjectMapper objectMapper = new ObjectMapper();
                GetCardsResponse getCardsResponse = objectMapper.readValue(response, GetCardsResponse.class);

                if (getCardsResponse != null && getCardsResponse.getData() != null) {
                    LoggerUtility.logInfo("CardManagementService", "Parsed cards successfully");
                    return getCardsResponse;
                } else {
                    LoggerUtility.logInfo("CardManagementService", "Failed to retrieve cards: No data in response");
                    return GetCardsResponse.fromCodeAndDescription(ResponseCode.FAILED, "No cards data found in the response");
                }
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to retrieve cards: Response was null or empty");
                return GetCardsResponse.fromCodeAndDescription(ResponseCode.FAILED, "Empty or null response from server");
            }
        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while fetching all cards: " + e.getMessage());
            return GetCardsResponse.fromCodeAndDescription(ResponseCode.FAILED, "Error fetching all cards: " + e.getMessage());
        }
    }


    public CardUpdateResponse updateState(String token, UpdateStatusRequest request) {
        if (token == null || token.isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.BAD_REQUEST, "Card Token is required");
        }

        LoggerUtility.logInfo("CardManagementService", "Request body: {}" + request);

        List<String> validCardStates = Arrays.asList(
                "nonactivated", "active", "suspended", "lost", "stolen",
                "fraud", "compliance", "debt", "created", "issued",
                "deleted", "expired", "cancelled"
        );

        if (!validCardStates.contains(request.getCardState())) {
            LoggerUtility.logError("CardManagementService", "Invalid card state: " + request.getCardState());
            return CardUpdateResponse.fromCodeAndDescription(
                    ResponseCode.REQUESTED_FUNCTION_NOT_SUPPORTED,
                    "Invalid card state: " + request.getCardState()
            );
        }

        try {
            String url = String.format(updateStateUrl, token);
            LoggerUtility.logInfo("CardManagementService", "Request URL: " + url);

            // Construct the request body
            JSONObject requestBody = new JSONObject();
            requestBody.put("cardState", request.getCardState());

            LoggerUtility.logInfo("CardManagementService", "Updating Card State for card token: " + token);

            Map<String, String> headers = new HashMap<>();

            // Make the HTTP PUT request
            CardUpdateResponse apiResponse = restClient.defaultPut(url, requestBody.toString(), headers, CardUpdateResponse.class);
            LoggerUtility.logInfo("CardManagementService", "Response body: " + apiResponse);

            // Check response and return appropriate value
            if (apiResponse != null && ResponseCode.SUCCESSFUL.equals(apiResponse.getResponseCode())) {
                LoggerUtility.logInfo("CardManagementService", "Card State Updated Successfully: " + apiResponse);
                return apiResponse;
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to update card state: " + apiResponse);
                return CardUpdateResponse.fromCodeAndDescription(
                        ResponseCode.FAILED,
                        "Failed to update card state: Unexpected response"
                );
            }
        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while updating card state: " + e.getMessage());
            return CardUpdateResponse.fromCodeAndDescription(
                    ResponseCode.FAILED,
                    "Failed to update card state: " + e.getMessage()
            );
        }
    }
}

