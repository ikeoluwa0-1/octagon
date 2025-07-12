package com.coralpay.octoplus.model;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString(exclude = "feeProducts")
@Entity
@Table
public class CardProduct {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private Long jcardCardProductId;
        private Long institutionId;
        private LocalDateTime createdDate;
        private LocalDateTime updatedDate;
        private String name;
        private String code;
        private String startDate;
        private String endDate;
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
        private String panStart;
        private String panEnd;
        private Long keySetId;

        @OneToMany(mappedBy = "cardProduct", cascade = CascadeType.ALL, orphanRemoval = true)
        private List<FeeProduct> feeProducts = new ArrayList<>();

        @OneToMany(mappedBy = "cardProduct", cascade = CascadeType.ALL, orphanRemoval = true)
        private List<VelocityProfileProduct> velocityProfileProducts = new ArrayList<>();
}
