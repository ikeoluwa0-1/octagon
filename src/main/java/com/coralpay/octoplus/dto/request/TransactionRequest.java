package com.coralpay.octoplus.dto.request;

import com.coralpay.octoplus.enums.AccountType;
import com.coralpay.octoplus.enums.EventType;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequest {
    private Long id;
    private Long groupId;
    private String localDate;
    private String captureDate;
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
    private String externalRefNo;
    private String destinationAccount;
    private Boolean forcePost;
    private AccountType accountType;
    private EventType eventType;
}