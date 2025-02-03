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
public class CardUploadResponse {
    private String responseCode;
    private String responseMessage;

    public static CardUploadResponse fromCodeAndDescription(String code, String description) {
        CardUploadResponse cardUpdateResponse = new CardUploadResponse();
        cardUpdateResponse.setResponseCode(code);
        cardUpdateResponse.setResponseMessage(description);
        return cardUpdateResponse;
    }
}
