package com.coralpay.octoplus.model;

import lombok.*;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor

public class AuthData {
    private String tokenType;
    private String accessToken;
    private String expiresIn;
    private Long expiresOn;
    private String notBefore;
}
