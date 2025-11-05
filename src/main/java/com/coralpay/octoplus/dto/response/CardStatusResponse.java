package com.coralpay.octoplus.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardStatusResponse {
    private String bin;
    private String lastFour;
    private String token;
    private String state;
    private LocalDate startDate;
    private LocalDate endDate;
    private String responseCode;
    private String responseMessage;

    public static CardStatusResponse fromCodeAndDescription(String code, String description) {
        CardStatusResponse cardStatusResponse = new CardStatusResponse();
        cardStatusResponse.setResponseCode(code);
        cardStatusResponse.setResponseMessage(description);
        return cardStatusResponse;
    }
}