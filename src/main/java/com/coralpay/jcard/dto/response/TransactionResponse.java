package com.coralpay.jcard.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponse {
        private String responseCode;
        private String responseMessage;
        private BalanceDto availableBalance;
        private BalanceDto ledgerBalance;
        private boolean success;
        private String approvalCode;
        private BigDecimal approvalAmount;

}
