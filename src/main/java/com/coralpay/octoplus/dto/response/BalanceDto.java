package com.coralpay.octoplus.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BalanceDto {
        private String currency;   // Currency code, e.g., NGN
        private BigDecimal amount;  // Balance amount, e.g., "10000.00"
}
