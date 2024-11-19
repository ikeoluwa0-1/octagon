//package com.coralpay.jcard.service;
//
//import com.coralpay.jcard.exception.InvalidCredentialsException;
//import com.coralpay.jcard.model.AuthData;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.SignatureAlgorithm;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import javax.crypto.SecretKey;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.Map;
//
//@Service
//public class AuthService {
//
//    @Value("${auth.client-id}")
//    private String expectedClientId;
//
//    @Value("${auth.client-secret}")
//    private String expectedClientSecret;
//
//    private final String issuer = "your-issuer";
//    private final String audience = "your-audience";
//
//    public AuthData generateAuthToken(String clientId, String clientSecret) {
//        if (!isValidClient(clientId, clientSecret)) {
//            throw new InvalidCredentialsException("Invalid client credentials");
//        }
//
//        SecretKey signingKey = Keys.hmacShaKeyFor(clientSecret.getBytes());
//
//        Map<String, Object> claims = getClaims(clientId);
//
//        String token = createToken(claims, signingKey);
//
//        AuthData authData = new AuthData();
//        authData.setTokenType("Bearer");
//        authData.setAccessToken(token);
//        authData.setExpiresIn("3600");
//        authData.setExpiresOn(new Date(System.currentTimeMillis() + 3600000).toString());
//        authData.setNotBefore(new Date().toString());
//
//        return authData;
//    }
//
//    private String createToken(Map<String, Object> claims, SecretKey signingKey) {
//        return Jwts.builder()
//                .setClaims(claims)
//                .setIssuer(issuer)
//                .setAudience(audience)
//                .setIssuedAt(new Date())
//                .setExpiration(new Date(System.currentTimeMillis() + 3600000))
//                .signWith(signingKey, SignatureAlgorithm.HS256)
//                .compact();
//    }
//
//    private Map<String, Object> getClaims(String clientId) {
//        Map<String, Object> claims = new HashMap<>();
//        claims.put("clientId", clientId);
//        claims.put("role", "partner");
//        return claims;
//    }
//
//    public boolean isValidClient(String clientId, String clientSecret) {
//        return clientId != null && clientSecret != null &&
//                clientId.equals(expectedClientId) &&
//                clientSecret.equals(expectedClientSecret);
//    }
//}



package com.coralpay.jcard.service;

import com.coralpay.jcard.exception.InvalidCredentialsException;
import com.coralpay.jcard.model.AuthData;
import com.coralpay.jcard.model.FinancialInstitution;
import com.coralpay.jcard.repository.FinancialInstitutionRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Value("${auth.issuer}")
    private String issuer;

    @Value("${auth.audience}")
    private String audience;

    @Autowired
    private final FinancialInstitutionRepository financialInstitutionRepository;

    public AuthService(FinancialInstitutionRepository financialInstitutionRepository) {
        this.financialInstitutionRepository = financialInstitutionRepository;
    }

    public AuthData generateAuthToken(String clientId, String clientSecret) {
        FinancialInstitution institution = financialInstitutionRepository.findByClientId(clientId)
                .filter(fi -> clientSecret.equals(fi.getClientSecret()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid client credentials"));

        SecretKey signingKey = Keys.hmacShaKeyFor(clientSecret.getBytes());

        Map<String, Object> claims = getClaims(clientId);

        String token = createToken(claims, signingKey);

        AuthData authData = new AuthData();
        authData.setTokenType("Bearer");
        authData.setAccessToken(token);
        authData.setExpiresIn("3600");
        authData.setExpiresOn(new Date(System.currentTimeMillis() + 3600000).toString());
        authData.setNotBefore(new Date().toString());

        return authData;
    }

    private String createToken(Map<String, Object> claims, SecretKey signingKey) {
        return Jwts.builder()
                .setClaims(claims)
                .setIssuer(issuer)
                .setAudience(audience)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    private Map<String, Object> getClaims(String clientId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("clientId", clientId);
        claims.put("role", "partner");
        return claims;
    }
}
