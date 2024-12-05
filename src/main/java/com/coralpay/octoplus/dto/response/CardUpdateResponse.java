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
public class CardUpdateResponse {
    private String responseCode;
    private String responseMessage;
    private String errors;
    private String error;

    public static CardUpdateResponse fromCodeAndDescription(String code, String description) {
        CardUpdateResponse cardUpdateResponse = new CardUpdateResponse();
        cardUpdateResponse.setResponseCode(code);
        cardUpdateResponse.setResponseMessage(description);
        return cardUpdateResponse;
    }
}
