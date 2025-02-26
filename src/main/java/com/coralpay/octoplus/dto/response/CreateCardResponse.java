package com.coralpay.octoplus.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateCardResponse {
    private String responseCode;
    private String responseMessage;
    private Long id;
    private String bin;
    private String lastFour;
    private String token;
    private String state;
    private LocalDate startDate;
    private LocalDate endDate;
    private CardHolderResponse cardHolder;
    private CardProductResponse cardProduct;
    private boolean smart;
    private boolean virtual;
    private String embossingName;
    private String pan;
    private boolean pinEnabled;
    private String errors;
    private String error;

    public static CreateCardResponse fromCodeAndDescription(String code, String description) {
        CreateCardResponse response = new CreateCardResponse();
        response.setResponseCode(code);
        response.setResponseMessage(description);
        return response;
    }
}

