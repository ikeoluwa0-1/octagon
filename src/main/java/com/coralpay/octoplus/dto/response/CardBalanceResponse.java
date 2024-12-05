package com.coralpay.octoplus.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardBalanceResponse {
    private String responseCode;
    private String responseMessage;
    private String date;
    private String layers;
    private double balance;
    private String journalCode;
    private String accountCode;

    public static CardBalanceResponse fromCodeAndDescription(String code, String description) {
        CardBalanceResponse cardBalanceResponse = new CardBalanceResponse();
        cardBalanceResponse.setResponseCode(code);
        cardBalanceResponse.setResponseMessage(description);
        return cardBalanceResponse;
    }
}

