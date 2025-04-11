package com.coralpay.octoplus.dto.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TokenResponse {
    private String responseCode;
    private String responseMessage;
    private String accessToken;
    private String refreshToken;
    private LocalDateTime expiresDate;


    public static TokenResponse fromCodeAndDescription(String code, String description) {
        TokenResponse tokenResponse = new TokenResponse();
        tokenResponse.setResponseCode(code);
        tokenResponse.setResponseMessage(description);
        return tokenResponse;
    }
}
