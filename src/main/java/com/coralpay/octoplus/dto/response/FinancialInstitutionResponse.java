package com.coralpay.octoplus.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Column;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FinancialInstitutionResponse {
        private String responseCode;
        private String responseMessage;
        private Long id;
        private String bin; // BIN (first 6–8 digits of the card number)
        private String name; // Name of the institution
        @Column(nullable = false)
        private String institutionCode; // Code of the institution
        private String country;
        private String contactName;
        private String contactEmail;
        private String contactPhoneNumber;
        private String contactAddress;
        private Boolean isActive;
        private String webhookUrl;
        private LocalDateTime createdDate;
        private String authKey;
        private List<FinancialInstitutionResponse> financialInstitutionResponses;

        public static FinancialInstitutionResponse fromCodeAndDescription(String code, String description) {
                FinancialInstitutionResponse financialInstitutionResponse = new FinancialInstitutionResponse();
                financialInstitutionResponse.setResponseCode(code);
                financialInstitutionResponse.setResponseMessage(description);
                return financialInstitutionResponse;
        }
}
