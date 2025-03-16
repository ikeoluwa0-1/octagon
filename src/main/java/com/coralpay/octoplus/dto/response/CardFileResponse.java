package com.coralpay.octoplus.dto.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardFileResponse {
    private String responseCode;
    private String responseMessage;
    private String fileName;
    private String uploadedDate;
    private List<CardFileResponse> cardFileResponses;

    public static CardFileResponse fromCodeAndDescription(String code, String description) {
        CardFileResponse cardUpdateResponse = new CardFileResponse();
        cardUpdateResponse.setResponseCode(code);
        cardUpdateResponse.setResponseMessage(description);
        return cardUpdateResponse;
    }

    public CardFileResponse(String fileName, String uploadedDate) {
        this.fileName = fileName;
        this.uploadedDate = uploadedDate;
    }
}
