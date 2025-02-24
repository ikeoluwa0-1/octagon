package com.coralpay.octoplus.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDate;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardProductRequest {
    private Long id;
    private String name;
    private String code;
    private String bin;
    private boolean active;
    private Long cardNumberLength;
    private boolean atm;
    private boolean moto;
    private boolean pos;
    private boolean tips;
    private boolean anonymous;
    private boolean ecommerce;
    private boolean smart;
    private LocalDate startDate;
    private LocalDate endDate;
    private String issuedAccount;
    private Long issuerId;
    private String feeAccount;
    private String bankCode;
    private String cardType;
}
