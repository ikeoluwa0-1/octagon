package com.coralpay.octoplus.util;


import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.response.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.Objects;

import static com.coralpay.octoplus.util.Ssa.disableSslVerification;

@Component
public class RestClient {


    private static final Gson gson = new Gson();

    private final RestTemplate restTemplate = new RestTemplate();

    private static final Logger logger = LoggerFactory.getLogger(RestClient.class);


    public ResponseEntity<String> defaultPostAsResponseEntity(String requestUrl, Object requestJson) {
        try {
            URI uri = new URI(requestUrl);
            HttpHeaders httpHeaders = new HttpHeaders();
            HttpEntity<String> requestEntity = new HttpEntity<>(convertToJsonString(requestJson), httpHeaders);
            disableSslVerification();
            ResponseEntity<String> result = restTemplate.exchange(uri, HttpMethod.POST, requestEntity, String.class);
            logger.info("default post to {} is: {}", requestUrl, result.getBody());
            return result;
        } catch (Exception restClientResponseException) {
            logger.error("An API error occurred: ", restClientResponseException);
        }
        return null;
    }

    public Object defaultPostAsObject(String requestJson, String requestUrl, Map<String, String> headers) {
        try {
            URI uri = new URI(requestUrl);
            HttpHeaders httpHeaders = new HttpHeaders();
            headers.forEach(httpHeaders::set);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestJson, httpHeaders);
            disableSslVerification();
            ResponseEntity<Object> result = restTemplate.exchange(uri, HttpMethod.POST, requestEntity, Object.class);
            if (result.getStatusCodeValue() == 200) {
                LoggerUtility.logInfo("defaultPost", "default post to " + requestUrl + " is: " + result.getBody());
                return result.getBody();
            }
            LoggerUtility.logInfo("defaultPost", "default post to " + requestUrl + " is: " + result.getBody());
        } catch (Exception restClientResponseException) {
            logger.error("An API error occurred: ", restClientResponseException);
        }
        return null;
    }

    public String defaultPostAsString(String requestJson, String requestUrl, Map<String, String> headers) {
        try {
            URI uri = new URI(requestUrl);
            HttpHeaders httpHeaders = new HttpHeaders();
            headers.forEach(httpHeaders::set);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestJson, httpHeaders);
            disableSslVerification();
            ResponseEntity<String> result = restTemplate.exchange(uri, HttpMethod.POST, requestEntity, String.class);
            if (result.getStatusCodeValue() == 200) {
                LoggerUtility.logInfo("defaultPost", "default post to " + requestUrl + " is: " + result.getBody());
                return result.getBody();
            }
            LoggerUtility.logInfo("defaultPost", "default post to " + requestUrl + " is: " + result.getBody());
        } catch (Exception restClientResponseException) {
            logger.error("An API error occurred: ", restClientResponseException);
        }
        return null;
    }

    public String defaultGet(String requestUrl, Map<String, String> headers, Class<String> responseClass) {
        try {
            URI uri = new URI(requestUrl);
            HttpHeaders httpHeaders = new HttpHeaders();
            headers.forEach(httpHeaders::set);
            HttpEntity<String> requestEntity = new HttpEntity<>(httpHeaders);
            disableSslVerification();
            LoggerUtility.logInfo("defaultGet", "default get to " + requestUrl);
            ResponseEntity<String> result = restTemplate.exchange(uri, HttpMethod.GET, requestEntity, String.class);
            logger.info("default get to {} is: {}", requestUrl, result.getBody());
            return result.getBody();
        } catch (Exception restClientResponseException) {
            LoggerUtility.logError("defaultGet", "An API error occurred: " + restClientResponseException.getMessage());
            return null;
        }
    }

    public GetCardsResponse getCardsResponseApi(String requestUrl, Map<String, String> headers) {
        ResponseEntity<GetCardsResponse> result;
        GetCardsResponse response = new GetCardsResponse();
        try {
            URI uri = new URI(requestUrl);
            HttpHeaders httpHeaders = new HttpHeaders();
            headers.forEach(httpHeaders::set);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Object> requestEntity = new HttpEntity<> (httpHeaders);
            LoggerUtility.logInfo("Request JSON URL", "payload: " + uri);
            LoggerUtility.logInfo("Http Headers", "headers: " + httpHeaders);
            disableSslVerification();
            result = restTemplate.exchange(uri, HttpMethod.GET, requestEntity, GetCardsResponse.class);
            LoggerUtility.logInfo("getCardResponseApi", "request to " + requestUrl + " returned: " + result.getBody());
            return result.getBody();
        } catch (Exception e) {
            LoggerUtility.logError("updateCardApi", "An API error occurred: " + e.getMessage());
            LoggerUtility.logError("updateCardApi", "Trace ====>: " + e);
            response.setResponseMessage(e.getMessage());
            response.setResponseCode("400");
            return response;
        }
    }








//    public String getBase64EncodedAuth(String username, String password) {
//        BASE64Encoder enc = new BASE64Encoder();
//        String paramsToEncode = username+":"+password;
//
//        return enc.encode( paramsToEncode.getBytes()).trim();
//    }

    public String sha512hash(String data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        md.update(data.getBytes());
        byte[] byteData = md.digest();
        StringBuffer hashCodeBuffer = new StringBuffer();
        for (int i = 0; i < byteData.length; i++) {
            hashCodeBuffer.append(Integer.toString((byteData[i] & 0xff) + 0x100, 16).substring(1));
        }
        return hashCodeBuffer.toString();
    }

    public static String convertToJsonString(Object request) {
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            return objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }

    HttpHeaders createMailHeaders() {
        return new HttpHeaders() {{
            set( "Content-Type", "application/json;charset=utf-8");
            set( "Accept", "application/json;charset=utf-8");
            set( "User-Agent", "Application" );
        }};
    }

    public MailResponse sendOtp(String requestJson, String requestUrl){
        MailResponse handler = new MailResponse();
        try {
            URI uri = new URI(requestUrl);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestJson,createMailHeaders());
            disableSslVerification();
            ResponseEntity<MailResponse> result = restTemplate.exchange(uri, HttpMethod.POST, requestEntity, MailResponse.class);
            if (result.getStatusCodeValue() == 200) {
                handler.setResponseCode(Objects.requireNonNull(result.getBody()).getResponseCode());
                handler.setResponseMessage(result.getBody().getResponseMessage());
            }
            LoggerUtility.logInfo("sendOtp", "The mail response: " + handler);

            return handler;
        }
        catch (Exception restClientResponseException){
            LoggerUtility.logInfo("sendOtp", "An API error occurred: " + restClientResponseException);
        }
        return null;
    }

    public <T> T get(String url, Class<T> responseType) {
        try {
            ResponseEntity<T> response = restTemplate.exchange(url, HttpMethod.GET, null, responseType);
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            LoggerUtility.logError("RestClient", "Error during GET request: " + e.getMessage());
            throw new RuntimeException("Failed to fetch data from the external service");
        }
    }

    public <T> T defaultPost(String requestUrl, Object requestJson, Map<String, String> headers, Class<T> responseType) {
        ResponseEntity<T> result = null;
        CreateCardResponse response = new CreateCardResponse();
        try {
            URI uri = new URI(requestUrl);
            HttpHeaders httpHeaders = new HttpHeaders();
            headers.forEach(httpHeaders::set);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Object> requestEntity = new HttpEntity<>(requestJson, httpHeaders);
            LoggerUtility.logInfo("Request JSON Payload", "payload: " + requestJson);
            LoggerUtility.logInfo("Http Headers", "headers: " + httpHeaders);
            disableSslVerification();
            result = restTemplate.exchange(uri, HttpMethod.POST, requestEntity, responseType);
            LoggerUtility.logInfo("defaultPost", "request to " + requestUrl + " returned: " + result.getBody());
            return result.getBody();
        } catch (Exception e) {
            LoggerUtility.logError("defaultPost", "An API error occurred: " + e.getMessage());
            return result.getBody();
        }
    }

    public CreateCardResponse createCardApi(String requestUrl, Object requestJson, Map<String, String> headers) {
        ResponseEntity<CreateCardResponse> result;
        CreateCardResponse response = new CreateCardResponse();
        try {
            URI uri = new URI(requestUrl);
            HttpHeaders httpHeaders = new HttpHeaders();
            headers.forEach(httpHeaders::set);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Object> requestEntity = new HttpEntity<>(requestJson, httpHeaders);
            LoggerUtility.logInfo("Request JSON Payload", "payload: " + requestJson);
            LoggerUtility.logInfo("Http Headers", "headers: " + httpHeaders);
            disableSslVerification();
            result = restTemplate.exchange(uri, HttpMethod.POST, requestEntity, CreateCardResponse.class);
            LoggerUtility.logInfo("createCardApi", "request to " + requestUrl + " returned: " + result.getBody());
            if (result.getStatusCode().equals(HttpStatus.CREATED)) {
                response = result.getBody();
                response.setResponseCode("201");
                response.setResponseMessage("Created");
                LoggerUtility.logInfo("createCardApi", "Final CreateCardResponse ---- " + response);
                return response;
            }else{
                response.setError(Objects.requireNonNull(result.getBody()).getError());
                response.setResponseCode(result.getStatusCode().toString());
                LoggerUtility.logInfo("createCardApi", "Final CreateCardResponse 2 ---- " + response);
                return response;
            }

        } catch (Exception e) {
            LoggerUtility.logError("createCardApi", "An API error occurred: " + e.getMessage());
            LoggerUtility.logError("createCardApi", "Trace ====>: " + e);
            response.setResponseMessage(e.getMessage());
            response.setResponseCode("400");
            return response;
        }
    }

    public <T> T defaultPut(String requestUrl, Object requestJson, Map<String, String> headers, Class<T> responseType) {
        ResponseEntity<T> result = null;
        try {
            URI uri = new URI(requestUrl);
            HttpHeaders httpHeaders = new HttpHeaders();
            headers.forEach(httpHeaders::set);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Object> requestEntity = new HttpEntity<>(requestJson, httpHeaders);
            LoggerUtility.logInfo("Request JSON Payload", "payload: " + requestJson);
            LoggerUtility.logInfo("Http Headers", "headers: " + httpHeaders);
            disableSslVerification();
            result = restTemplate.exchange(uri, HttpMethod.PUT, requestEntity, responseType);
            LoggerUtility.logInfo("defaultPut", "request to " + requestUrl + " returned: " + result.getBody());
            return result.getBody();
        } catch (Exception e) {
            LoggerUtility.logError("defaultPut", "An API error occurred: " + e.getMessage());
            return result.getBody();
        }
    }

    public CardUpdateResponse updateCardApi(String requestUrl, Object requestJson, Map<String, String> headers) {
        ResponseEntity<CardUpdateResponse> result;
        CardUpdateResponse response = new CardUpdateResponse();
        try {
            URI uri = new URI(requestUrl);
            HttpHeaders httpHeaders = new HttpHeaders();
            headers.forEach(httpHeaders::set);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Object> requestEntity = new HttpEntity<>(requestJson, httpHeaders);
            LoggerUtility.logInfo("Request JSON Payload", "payload: " + requestJson);
            LoggerUtility.logInfo("Http Headers", "headers: " + httpHeaders);
            disableSslVerification();
            result = restTemplate.exchange(uri, HttpMethod.PUT, requestEntity, CardUpdateResponse.class);
            LoggerUtility.logInfo("updateCardApi", "request to " + requestUrl + " returned: " + result.getBody());
            if (result.getStatusCode().equals(HttpStatus.OK)) {
                // response = result.getBody();
                response.setResponseCode("200");
                response.setResponseMessage("Success");
                LoggerUtility.logInfo("updateCardApi", "Final CardUpdateResponse ---- " + response);
                return response;
            }else{
                response.setError(Objects.requireNonNull(result.getBody()).getError());
                response.setErrors(Objects.requireNonNull(result.getBody()).getErrors());
                response.setResponseCode(result.getStatusCode().toString());
                LoggerUtility.logInfo("updateCardApi", "Final CardUpdateResponse 2 ---- " + response);
                return response;
            }

        } catch (Exception e) {
            LoggerUtility.logError("updateCardApi", "An API error occurred: " + e.getMessage());
            LoggerUtility.logError("updateCardApi", "Trace ====>: " + e);
            response.setResponseMessage(e.getMessage());
            response.setResponseCode("400");
            return response;
        }
    }

    public TransactionResponse sendTransactionApi(String requestUrl, Object requestJson, Map<String, String> headers) {
        ResponseEntity<String> result;
        TransactionResponse response;
        try {
            URI uri = new URI(requestUrl);
            HttpHeaders httpHeaders = new HttpHeaders();
            headers.forEach(httpHeaders::set);
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Object> requestEntity = new HttpEntity<>(requestJson, httpHeaders);

            LoggerUtility.logInfo("Request JSON Payload", "payload: " + requestJson);
            LoggerUtility.logInfo("Http Headers", "headers: " + httpHeaders);

            disableSslVerification();

            result = restTemplate.exchange(uri, HttpMethod.POST, requestEntity, String.class);

            LoggerUtility.logInfo("sendTransactionApi", "Raw response from bank: " + result.getBody());
            LoggerUtility.logInfo("sendTransactionApi", "request to " + requestUrl + " returned status: " + result.getStatusCode());

            ObjectMapper objectMapper = new ObjectMapper();
            response = objectMapper.readValue(result.getBody(), TransactionResponse.class);

            if (response == null) {
                LoggerUtility.logError("sendTransactionApi", "Received null response from bank");
                response = TransactionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Received null response from bank");
            }

            return response;

        } catch (Exception e) {
            LoggerUtility.logError("sendTransactionApi", "An API error occurred: " + e.getMessage());
            LoggerUtility.logError("sendTransactionApi", "Trace ====>: " + e);
            return TransactionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending transaction: " + e.getMessage());
        }
    }
}