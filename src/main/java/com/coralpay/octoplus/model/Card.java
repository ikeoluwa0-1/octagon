package com.coralpay.octoplus.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class Card {
    private Long id;
    private String bin;
    private String lastFour;
    private String token;
    private String state;
    private String startDate;
    private String endDate;

    @JsonProperty("cardHolder")
    private CardHolder cardHolder;

    @JsonProperty("cardProduct")
    private CardProduct cardProduct;

    private String accountCode;
    private boolean smart;
    private boolean virtual;
    private String pinEnabled;
    private String embossingName;
}
