package com.coralpay.octoplus.model;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class CardProduct {
        private int id;
        private String name;
        private String code;
        private LocalDate startDate;
        private LocalDate endDate;
        private boolean active;
        private boolean atm;
        private boolean pos;
        private boolean moto;
        private boolean ecommerce;
        private boolean tips;
        private boolean anonymous;
        private int issuerId;
        private String issuedAccountCode;
        private String feeAccountCode;
        private String lossesAccountCode;
        private String bin;
        private int cardNumberLength;
        private boolean smart;
        private boolean randomCardNumber;
        private String cardType;
        private boolean renewable;
        private int expAfterMonth;
        private int panLength;
        private List<String> transactionTypes;
}
