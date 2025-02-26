package com.coralpay.octoplus.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateCardProductDto {
    private Long id;
    private String name;
    private String code;
    private String bin;
    private Boolean active;
    private Long cardNumberLength;
    private Boolean atm;
    private Boolean moto;
    private Boolean pos;
    private Boolean tips;
    private Boolean anonymous;
    private Boolean ecommerce;
    private Boolean smart;
    private String startDate;
    private String endDate;
    private String issuedAccount;
    private Long issuerId;
    private String feeAccount;
    private String bankCode;
    private String cardType;
}
