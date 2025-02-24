package com.coralpay.octoplus.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardProductResponse {
        private String responseCode;
        private String responseMessage;
        private Long id;
        private Long jcardCardProductId;
        private Long institutionId;
        private String name;
        private String code;
        private LocalDate startDate;
        private LocalDate endDate;
        private boolean active;
        private boolean atm;
        private boolean pos;
        private boolean moto;
        private boolean ecommerce;
        private boolean tips;
        private boolean anonymous;
        private Long issuerId;
        private String issuedAccountCode;
        private String feeAccountCode;
        private String lossesAccountCode;
        private String bin;
        private Long cardNumberLength;
        private boolean smart;
        private boolean randomCardNumber;
        private String cardType;
        private boolean renewable;
        private Long expAfterMonth;
        private Long panLength;
        private String issuedAccount;
        private String feeAccount;
        private String bankCode;
        private List<CardProductResponse> cardProductResponses;

        public static CardProductResponse fromCodeAndDescription(String code, String description) {
                CardProductResponse cardProductResponse = new CardProductResponse();
                cardProductResponse.setResponseCode(code);
                cardProductResponse.setResponseMessage(description);
                return cardProductResponse;
        }
}
