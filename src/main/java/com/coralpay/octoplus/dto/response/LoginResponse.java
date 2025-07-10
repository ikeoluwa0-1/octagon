package com.coralpay.octoplus.dto.response;


import com.coralpay.octoplus.model.Role;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponse {
    private String responseCode;
    private String responseMessage;
    private String username;
    private Long institutionId;
    private String institutionCode;
    private String adminId;
    private String firstname;
    private String lastname;
    private Boolean isActive;
    private String token;
    private String refreshToken;
    private LocalDateTime expiresDate;
    private LocalDateTime createdDate;
    private Set<Role> roles;


    public static LoginResponse fromCodeAndDescription(String code, String description) {
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setResponseCode(code);
        loginResponse.setResponseMessage(description);
        return loginResponse;
    }
}
