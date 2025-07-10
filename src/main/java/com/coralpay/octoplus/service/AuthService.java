package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.LoginRequest;
import com.coralpay.octoplus.dto.response.LoginResponse;
import com.coralpay.octoplus.dto.response.TokenResponse;
import com.coralpay.octoplus.model.FinancialInstitution;
import com.coralpay.octoplus.model.User;
import com.coralpay.octoplus.repository.FinancialInstitutionRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Value("${auth.secret-key}")
    private String secretKey;

    @Value("${auth.issuer}")
    private String issuer;

    @Value("${auth.audience}")
    private String audience;

    @Value("${auth.token.accessTokenExpiration}")
    private Long accessTokenExpiration;

    @Value("${auth.token.refreshTokenExpiration}")
    private Long refreshTokenExpiration ;

    @Value("${login.attempt}")
    private int loginAttempt;

    private final AuthenticationManager authenticationManager;

    private final CustomUserDetailsService userDetailsService;

    private final UserService userService;

    private final FinancialInstitutionRepository financialInstitutionRepository;


    public LoginResponse loginUser(LoginRequest loginRequest) {
        if (loginRequest.getUsername() == null || loginRequest.getUsername().isEmpty()) {
            return LoginResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Username is required");
        }
        if (loginRequest.getPassword() == null || loginRequest.getPassword().isEmpty()) {
            return LoginResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "password is required");
        }

        LoginResponse loginResponse = new LoginResponse();
        LoggerUtility.logInfo("loginUser", ":::::::::: login Request %s::::::::::::: " + loginRequest.getUsername());
        User user = userService.loginUser(loginRequest);
        if (user != null) {
            if (user.getLoginStatus()) {
                // FIRST TIME LOGIN
                if (user.getPasswordChangedDate() == null) {
                    return LoginResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Change password Required, account has not been activated");
                }
                if (!user.getIsActive()) {
                    return LoginResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "PortalUser Account Deactivated, please contact Administrator");
                }
                if ((user.getLoginAttempt() != null && user.getLoginAttempt() >= loginAttempt) || user.getLockedDate() != null) {
                    // lock account after x failed attempts or locked date is not null
                    userService.lockLogin(user.getUsername());
                    return LoginResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "This account has been locked, Kindly contact Administrator");
                }
            } else {
                // update login failed count and failed login date
                userService.updateFailedLogin(user.getUsername());
                return LoginResponse.fromCodeAndDescription(ResponseCode.UNAUTHORIZED, "Invalid Login details.");
            }
        } else {
            // NO NEED TO update login failed count and failed login date SINCE IT DOES NOT EXIST
            return LoginResponse.fromCodeAndDescription(ResponseCode.UNAUTHORIZED, "Login details do not exist");
        }

        FinancialInstitution financialInstitution = financialInstitutionRepository.findFinancialInstitutionById(user.getInstitutionId());
        if (financialInstitution == null) {
            return LoginResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid institutionId " + user.getInstitutionId());
        }


        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
        String token = generateAccessToken(userDetails);
        String refreshToken = generateRefreshToken(userDetails);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiryDate = now.plus(Duration.ofMillis(accessTokenExpiration));
        userService.updateLogin(user.getUsername());

        loginResponse.setToken("Bearer "+token);
        loginResponse.setRefreshToken(refreshToken);
        loginResponse.setExpiresDate(expiryDate);
        loginResponse.setUsername(user.getUsername());
        loginResponse.setInstitutionId(user.getInstitutionId());
        loginResponse.setInstitutionCode(financialInstitution.getInstitutionCode());
        loginResponse.setFirstname(user.getFirstname());
        loginResponse.setLastname(user.getLastname());
        loginResponse.setIsActive(user.getIsActive());
        loginResponse.setCreatedDate(user.getCreatedDate());
        loginResponse.setRoles(user.getRoles());
        loginResponse.setResponseCode(ResponseCode.SUCCESSFUL);
        loginResponse.setResponseMessage("Successful");
        return loginResponse;
    }

    public String generateAccessToken(UserDetails username) {
        return generateToken(username, accessTokenExpiration);
    }

    public String generateRefreshToken(UserDetails username) {
        return generateToken(username, refreshTokenExpiration);
    }

    private String generateToken(UserDetails userDetails, long expiration) {
        Map<String, Object> claims = new HashMap<>();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        String subject = userDetails.getUsername();
        claims.put("username", subject);
        claims.put("roles", userDetails.getAuthorities());
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuer(issuer)
                .setAudience(audience)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public TokenResponse accessToken(LoginRequest loginRequest) {
        if (loginRequest.getUsername() == null || loginRequest.getUsername().isEmpty()) {
            return TokenResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Username is required");
        }
        if (loginRequest.getPassword() == null || loginRequest.getPassword().isEmpty()) {
            return TokenResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "password is required");
        }

        TokenResponse tokenResponse = new TokenResponse();
        LoggerUtility.logInfo("loginUser", ":::::::::: login Request %s::::::::::::: " + loginRequest.getUsername());
        User user = userService.loginUser(loginRequest);
        if (user != null) {
            if (user.getLoginStatus()) {
                // FIRST TIME LOGIN

                if (!user.getIsActive()) {
                    return TokenResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "User Account Deactivated, please contact Administrator");
                }

            } else {
                return TokenResponse.fromCodeAndDescription(ResponseCode.UNAUTHORIZED, "Invalid User details.");
            }
        } else {
            // NO NEED TO update login failed count and failed login date SINCE IT DOES NOT EXIST
            return TokenResponse.fromCodeAndDescription(ResponseCode.UNAUTHORIZED, "User details do not exist");
        }


        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
        String token = generateAccessToken(userDetails);
        String refreshToken = generateRefreshToken(userDetails);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiryDate = now.plus(Duration.ofMillis(accessTokenExpiration));

        userService.updateLogin(user.getUsername());

        tokenResponse.setAccessToken("Bearer "+token);
        tokenResponse.setRefreshToken(refreshToken);
        tokenResponse.setExpiresDate(expiryDate);
        tokenResponse.setResponseCode(ResponseCode.SUCCESSFUL);
        tokenResponse.setResponseMessage("Successful");
        return tokenResponse;
    }

    public TokenResponse refresh(String refreshToken) {
        TokenResponse tokenResponse = new TokenResponse();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiryDate = now.plus(Duration.ofMillis(accessTokenExpiration));
        String username = extractUsername(refreshToken);
        UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
        if (validateToken(refreshToken, userDetails)) {
            String newAccessToken = generateAccessToken(userDetails);
            tokenResponse.setAccessToken("Bearer "+newAccessToken);
            tokenResponse.setRefreshToken(refreshToken);
            tokenResponse.setExpiresDate(expiryDate);
            tokenResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            tokenResponse.setResponseMessage("Successful");
            return tokenResponse; // reuse same refreshToken
        }
        throw new RuntimeException("Invalid refresh token. Kindly log in");
    }
}
