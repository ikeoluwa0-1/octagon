package com.coralpay.octoplus.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponse {
    private Long id;
    private String responseCode;
    private String responseMessage;
    private String username;
    private Long institutionId;
    private String firstname;
    private String lastname;
    private Boolean isActive;
    private LocalDateTime createdDate;
    private List<String> roles;
    private List<String> permissions;
    private List<UserResponse> users;
    private String phoneNumber;

    public static UserResponse fromCodeAndDescription(String code, String description) {
        UserResponse userResponse = new UserResponse();
        userResponse.setResponseCode(code);
        userResponse.setResponseMessage(description);
        return userResponse;
    }
}
