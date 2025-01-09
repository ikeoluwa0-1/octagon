package com.coralpay.octoplus.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionResponse {
        private String responseCode;
        private String responseMessage;
        private BalanceDto availableBalance;
        private BalanceDto ledgerBalance;
        private boolean success;
        private String status;
        private String approvalCode;
        private String rrn;
        private BigDecimal approvalAmount;

        public static TransactionResponse fromCodeAndDescription(String code, String description) {
                TransactionResponse transactionResponse = new TransactionResponse();
                transactionResponse.setResponseCode(code);
                transactionResponse.setResponseMessage(description);
                return transactionResponse;
        }
}
