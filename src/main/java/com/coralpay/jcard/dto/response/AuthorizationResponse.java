package com.coralpay.jcard.dto.response;

import lombok.*;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthorizationResponse {
        private String responseCode;
        private String responseMessage;
        private AvailableBalance availableBalance;
        private LedgerBalance ledgerBalance;
        private boolean success;
        private String approvalCode;
        private String approvalAmount;

    public class AvailableBalance {
        private int currency;
        private String amount;
    }

    public class LedgerBalance {
        private int currency;
        private String amount;
    }
}
