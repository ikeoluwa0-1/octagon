package com.coralpay.authapp.model;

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
    private String expiresOn;
    private String notBefore;
}
