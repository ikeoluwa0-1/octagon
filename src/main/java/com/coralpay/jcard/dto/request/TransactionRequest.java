package com.coralpay.jcard.dto.request;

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
    private String accountType;
    private String eventType;

    public static class Acceptor {
        private String name;
        private String address;
        private String postalCode;
        private String city;
        private String state;
        private String country;
        private String mid;
        private String tid;
    }

    public static class Fee {
        private String currency;
        private BigDecimal amount;
        private String type;
    }

    public static class MetaData {
        private String riskScore;
        @JsonProperty(value = "3DSData")
        private String threeDSData;
    }
}