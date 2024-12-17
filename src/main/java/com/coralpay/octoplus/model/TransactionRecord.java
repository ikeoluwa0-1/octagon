package com.coralpay.octoplus.model;

import com.coralpay.octoplus.enums.AccountType;
import com.coralpay.octoplus.enums.EventType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
@Entity
@Table
public class TransactionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long jcardId;
    private String groupId;
    private OffsetDateTime localDate;
    private OffsetDateTime captureDate;
    private String token;
    private String cardNo;
    private String stan;
    private String rrn;
    private BigDecimal transactionAmount;
    private String transactionCurrency;
    private BigDecimal reconciliationAmount;
    private String reconciliationCurrency;
    private BigDecimal cardholderBillingAmount;
    private String cardholderBillingCurrency;
    private BigDecimal cashbackBillingAmount;
    private String cashbackBillingCurrency;
    private String responseCode;
    private boolean forcePost;
    private boolean success;
    private String responseMessage;

    @Enumerated(EnumType.STRING)
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    private EventType eventType;

    @Column(unique = true, nullable = false)
    private String externalRefNo;

    private String sourceAccount;
    private String destinationAccount;

    @Embedded
    private MetaData metaData;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "transaction_id")
    private List<Fee> fees;

    @Embedded
    private Acceptor acceptor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institution_id", referencedColumnName = "id", nullable = false)
    @JsonIgnore
    private FinancialInstitution financialInstitution;
}
