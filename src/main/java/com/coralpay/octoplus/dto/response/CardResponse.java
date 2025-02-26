package com.coralpay.octoplus.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class CardResponse {
    private Long id;
    private String bin;
    private String lastFour;
    private String token;
    private String state;
    private String startDate;
    private String endDate;

    @JsonProperty("cardHolder")
    private CardHolderResponse cardHolder;

    @JsonProperty("cardProduct")
    private CardProductResponse cardProduct;

    private String accountCode;
    private boolean smart;
    private boolean virtual;
    private String pinEnabled;
    private String embossingName;
}
