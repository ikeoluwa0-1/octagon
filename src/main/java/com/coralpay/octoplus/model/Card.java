package com.coralpay.octoplus.model;

import lombok.*;

import java.time.LocalDate;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class Card {
    private int id;
    private String bin;
    private String lastFour;
    private String token;
    private String state;
    private LocalDate startDate;
    private LocalDate endDate;
    private CardHolder cardHolder;
    private CardProduct cardProduct;
    private String accountCode;
    private boolean smart;
    private boolean virtual;
    private String embossingName;
}
