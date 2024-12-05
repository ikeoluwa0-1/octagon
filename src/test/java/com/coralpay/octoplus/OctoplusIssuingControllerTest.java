package com.coralpay.octoplus;

import com.coralpay.octoplus.model.AuthData;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

    @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
    public class OctoplusIssuingControllerTest {

        @Autowired
        private TestRestTemplate restTemplate;

        @Test
        @Disabled("Test is disabled temporarily")
        public void testGenerateTokenSuccess() {
            ResponseEntity<AuthData> response = restTemplate.postForEntity("/authorization?clientId=testClientId&clientSecret=testClientSecret", null, AuthData.class);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody().getAccessToken());
        }

        @Test
        @Disabled("Test is disabled temporarily")
        public void testGenerateTokenInvalidCredentials() {
            ResponseEntity<String> response = restTemplate.postForEntity("/authorization?clientId=wrongId&clientSecret=wrongSecret", null, String.class);
            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        }
    }

