package com.coralpay.octoplus.model;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDate;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
@Entity
@Table
public class CardProduct {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private Long jcardCardProductId;
        private Long institutionId;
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
        private Long issuerId;
        private String issuedAccountCode;
        private String feeAccountCode;
        private String lossesAccountCode;
        private String bin;
        private Long cardNumberLength;
        private boolean smart;
        private boolean randomCardNumber;
        private String cardType;
        private boolean renewable;
        private Long expAfterMonth;
        private Long panLength;
        private String issuedAccount;
        private String feeAccount;
        private String bankCode;
}
