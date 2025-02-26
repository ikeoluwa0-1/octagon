package com.coralpay.octoplus.util;

import com.coralpay.octoplus.exception.IllegalArgumentException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class Utility {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * Generates a clientId using the first three letters of the name and a random 7-digit number.
     *
     * @param name the name of the institution
     * @return the generated clientId
     */
    public static String generateClientId(String name) {
        if (name == null || name.length() < 3) {
            throw new IllegalArgumentException("Name must be at least 3 characters long.");
        }

        // Get the first three letters of the name, converted to uppercase
        String prefix = name.substring(0, 3).toUpperCase();

        // Generate a random 7-digit number
        int randomNumber = SECURE_RANDOM.nextInt(9000000) + 1000000; // Ensures a 7-digit number

        return prefix + randomNumber;
    }

    /**
     * Generates a secure client secret.
     *
     * @param length the desired length of the client secret
     * @return a base64-encoded random string
     */
    public static String generateClientSecret(int length) {
        byte[] randomBytes = new byte[length];
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    /**
     * Generates both clientId and clientSecret.
     *
     * @param name        the name of the institution
     * @param secretLength the desired length of the clientSecret
     * @return a Pair containing clientId and clientSecret
     */
    public static Pair<String, String> generateClientCredentials(String name, int secretLength) {
        String clientId = generateClientId(name);
        String clientSecret = generateClientSecret(secretLength);
        return new Pair<>(clientId, clientSecret);
    }

    // Pair class to hold two related values
    public static class Pair<K, V> {
        private final K key;
        private final V value;

        public Pair(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public K getKey() {
            return key;
        }

        public V getValue() {
            return value;
        }
    }

    public static String generateOTP() {
        Random random = new Random();
        // Generate a random 4-digit number (1000-9999)
        int otp = 1000 + random.nextInt(9000);
        return String.valueOf(otp);
    }

    public static LocalDateTime tokenExpiration() {
        LocalDateTime currentDateTime = LocalDateTime.now();
        // Add 10 minutes to the current date and time
        LocalDateTime newDateTime = currentDateTime.plusMinutes(5);
        return newDateTime;
    }

    public static String maskPassword(String payload) {
        if (payload == null || payload.isEmpty()) {
            return payload;
        }
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(payload);
            if (rootNode.has("password")) {
                ((ObjectNode) rootNode).put("password", "******");
            }
            return objectMapper.writeValueAsString(rootNode);
        } catch (Exception e) {
            LoggerUtility.logError("maskPassword", "Error masking password: " + e.getMessage());
            return payload;
        }
    }

    public static String extractErrorObject(String jsonResponse) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(jsonResponse);
            String responseMessage = rootNode.get("responseMessage").asText();

            // Extract JSON object inside responseMessage using regex
            Pattern pattern = Pattern.compile("\\{.*?}");
            Matcher matcher = pattern.matcher(responseMessage);

            if (matcher.find()) {
                return matcher.group();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Error parsing response";
    }
}
