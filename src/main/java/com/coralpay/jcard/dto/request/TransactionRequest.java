package com.coralpay.jcard.dto.request;

import com.coralpay.jcard.enums.AccountType;
import com.coralpay.jcard.enums.EventType;
import com.coralpay.jcard.enums.FeeType;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequest {
    private Long id;
    private Long groupId;
    private LocalDateTime localDate;
    private LocalDateTime captureDate;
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
    private MetaData metaData;
    private List<Fee> fees;
    private Acceptor acceptor;
    private String sourceAccount;
    private String destinationAccount;
    private Boolean forcePost;
    private AccountType accountType;
    private EventType eventType;
}