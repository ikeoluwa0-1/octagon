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
@ToString
@Entity
@Table
public class VelocityProfile {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private Long jcardVelocityProfileId;
        private Long institutionId;
        private LocalDateTime createdDate;
        private LocalDateTime updatedDate;
        private String name;
        private Long usageLimit;
        private boolean active;
        private boolean approvalsOnly;
        private boolean scopeCard;
        private boolean scopeAccount;
        private boolean validOnPurchase;
        private boolean validOnWithdrawal;
        private boolean validOnTransfer;
        private boolean validOnCredit;
        private String currencyCode;
        private Long amountLimit;
        private Long numberOfDays;
        private boolean scopeMonthly;
        private boolean scopeDaily;

        @OneToMany(mappedBy = "velocityProfile", cascade = CascadeType.ALL, orphanRemoval = true)
        private List<VelocityProfileProduct> velocityProfileProducts = new ArrayList<>();
}
