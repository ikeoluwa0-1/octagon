package com.coralpay.octoplus.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class FinancialInstitutionRequest {
    private Long id;
    private String bin; // BIN (first 6–8 digits of the card number)
    private String name; // Name of the institution
    private String institutionCode; // Code of the institution
    private String country;
    private String contactName;
    private String contactEmail;
    private String contactPhoneNumber;
    private String contactAddress;
    private String webhookUrl;
    private CardProductRequest cardProduct;
    private VelocityProfileRequest velocityProfile;
}