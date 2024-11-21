package com.coralpay.jcard.service;

import com.coralpay.jcard.exception.BadRequest;
import com.coralpay.jcard.model.AuthData;
import com.coralpay.jcard.model.FinancialInstitution;
import com.coralpay.jcard.repository.FinancialInstitutionRepository;
import com.coralpay.jcard.util.ResponseUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class AuthService {

    @Value("${auth.secret-key}")
    private String secretKey;

    @Value("${auth.issuer}")
    private String issuer;

    @Value("${auth.audience}")
    private String audience;

    @Value("${auth.token.expiresIn}")
    private String expiresIn;

    @Value("${auth.token.expiresDuration}")
    private Long expiresDuration;

    private final FinancialInstitutionRepository financialInstitutionRepository;

    @Autowired
    public AuthService(FinancialInstitutionRepository financialInstitutionRepository) {
        this.financialInstitutionRepository = financialInstitutionRepository;
    }

    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public AuthData generateAuthToken(String clientId, String clientSecret) {
        FinancialInstitution institution = financialInstitutionRepository.findByClientId(clientId)
                .filter(fi -> clientSecret.equals(fi.getClientSecret()))
                .orElseThrow(() -> new BadRequest(
                        ResponseUtil.createResponseHeader("01", "Invalid client credentials"),
                        BadRequest.ErrorContext.AUTHENTICATE
                ));

        Map<String, Object> claims = getClaims(clientId);
        String token = createToken(claims);

        AuthData authData = new AuthData();
        authData.setTokenType("Bearer");
        authData.setAccessToken("Bearer " + token);
        authData.setExpiresIn(expiresIn);
        authData.setExpiresOn(System.currentTimeMillis() + expiresDuration);
        authData.setNotBefore(new Date().toString());

        return authData;
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        extraClaims.put("clientId", userDetails.getUsername());
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuer(issuer)
                .setAudience(audience)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiresDuration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean isTokenValid(String token, String clientId) {
        final String tokenClientId = extractClaim(token, claims -> claims.get("clientId", String.class));
        return (clientId.equals(tokenClientId)) && !isTokenExpired(token);
    }

    private String createToken(Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setIssuer(issuer)
                .setAudience(audience)
                .setIssuedAt(new Date())
                .setSubject(String.valueOf(claims.get("clientId")))
                .setExpiration(new Date(System.currentTimeMillis() + expiresDuration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractClientId(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private Map<String, Object> getClaims(String clientId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("clientId", clientId);
        return claims;
    }
}
