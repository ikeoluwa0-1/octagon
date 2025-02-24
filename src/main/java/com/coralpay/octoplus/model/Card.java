package com.coralpay.octoplus.model;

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
    private CardHolder cardHolder;
    private CardProduct cardProduct;
    private String accountCode;
    private boolean smart;
    private boolean virtual;
    private String embossingName;
}
