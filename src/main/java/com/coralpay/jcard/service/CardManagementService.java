package com.coralpay.jcard.service;
//public class CardManagementService {
//
//}


import com.coralpay.jcard.dto.request.CreateCardRequest;
import com.coralpay.jcard.dto.response.CreateCardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class CardManagementService {

    private final RestTemplate restTemplate;

    public CreateCardResponse createCard(CreateCardRequest cardRequest) {
        String url = "http://172.28.12.23:8081/jcard/api/cards";

        HttpHeaders headers = new HttpHeaders();
        headers.set("version", "1.0");
        headers.set("consumer-id", "c400ded2-f9cc-11e4-accc-3c15c2cf79f2");
        headers.set("hash", "12b12b12");
        headers.set("Content-Type", "application/json");

        HttpEntity<CreateCardRequest> requestEntity = new HttpEntity<>(cardRequest, headers);
        ResponseEntity<CreateCardResponse> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, CreateCardResponse.class);

        return response.getBody();
    }

    public ResponseEntity<String> activateCard(String token) {
        String url = "http://172.28.12.23:8081/jcard/api/cards/" + token + "/activate";

        HttpHeaders headers = new HttpHeaders();
        headers.set("version", "1.0");
        headers.set("consumer-id", "c400ded2-f9cc-11e4-accc-3c15c2cf79f2");
        headers.set("timestamp", "1556287627375");
        headers.set("nonce", "13f194a1-a890-460e-b51f-b66d63bb6802");
        headers.set("hash", "12b12b12");
        headers.set("Content-Type", "application/json");

        HttpEntity<String> requestEntity = new HttpEntity<>("", headers);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, requestEntity, String.class);

        return response;
    }

    public ResponseEntity<String> renewCard(String token, String renewReason) {
        String url = "http://172.28.12.23:8081/jcard/api/cards/" + token + "/renew";

        HttpHeaders headers = new HttpHeaders();
        headers.set("version", "1.0");
        headers.set("consumer-id", "c400ded2-f9cc-11e4-accc-3c15c2cf79f2");
        headers.set("timestamp", "1556287627375");
        headers.set("nonce", "13f194a1-a890-460e-b51f-b66d63bb6802");
        headers.set("hash", "12b12b12");
        headers.set("Content-Type", "application/json");

        String requestBody = "{ \"renewReason\": \"" + renewReason + "\" }";
        HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, requestEntity, String.class);

        return response;
    }

    public ResponseEntity<String> resetPin(String token, String pin) {
        String url = "http://172.28.12.23:8081/jcard/api/cards/" + token + "/resetpin";

        HttpHeaders headers = new HttpHeaders();
        headers.set("version", "1.0");
        headers.set("consumer-id", "c400ded2-f9cc-11e4-accc-3c15c2cf79f2");
        headers.set("timestamp", "1556287627375");
        headers.set("nonce", "13f194a1-a890-460e-b51f-b66d63bb6802");
        headers.set("hash", "12b12b12");
        headers.set("Content-Type", "application/json");

        String requestBody = "{ \"pin\": \"" + pin + "\" }";
        HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, requestEntity, String.class);

        return response;
    }
}
