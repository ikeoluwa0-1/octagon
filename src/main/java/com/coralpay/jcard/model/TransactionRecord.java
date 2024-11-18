package com.coralpay.jcard.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
    @Column(name = "id")
    private Long id;
    @Column(name = "jcard_id")
    private Long jcardId;
    @Column(name = "group_id")
    private String groupId;
    @Column(name = "local_date")
    private LocalDateTime localDate;
    @Column(name = "capture_date")
    private LocalDateTime captureDate;
    @Column(name = "token")
    private String token;
    @Column(name = "card_no")
    private String card_no;
    @Column(name = "stan")
    private String stan;
    @Column(name = "rrn")
    private String rrn;
    @Column(name = "transaction_amount")
    private BigDecimal transactionAmount;
    @Column(name = "transaction_currency")
    private String transactionCurrency;
    @Column(name = "reconciliation_amount")
    private BigDecimal reconciliationAmount;
    @Column(name = "reconciliation_currency")
    private String reconciliationCurrency;
    @Column(name = "cardholder_billing_amount")
    private BigDecimal cardholderBillingAmount;
    @Column(name = "cardholder_billing_currency")
    private String cardholderBillingCurrency;
    @Column(name = "cashback_billing_amount")
    private BigDecimal cashbackBillingAmount;
    @Column(name = "cashback_billing_currency")
    private String cashbackBillingCurrency;
    @Column(name = "response_code")
    private String responseCode;
    private boolean forcePost;
    private String accountType;
    private String eventType;
    private String sourceAccount;
    private String destinationAccount;

    @Embedded
    private MetaData metaData;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "transaction_id")
    private List<Fee> fees;

    @Embedded
    private Acceptor acceptor;
}
