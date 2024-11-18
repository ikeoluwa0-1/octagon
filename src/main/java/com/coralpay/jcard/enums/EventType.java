package com.coralpay.jcard.enums;

public enum EventType {

        CREDIT_AUTH("Credit authorization"),
        CREDIT_AUTH_ADVICE("Credit authorization advice"),
        VOID("Void transaction"),
        FINANCIAL_AUTH("Financial authorization"),
        FINANCIAL_CREDIT_AUTH("Financial credit transaction"),
        AUTH_REVERSAL("Authorization transaction reversal"),
        AUTH_ADVICE("Authorization advice"),
        RETURN("Return transaction"),
        RETURN_REVERSAL("Return transaction reversal"),
        BALANCE_INQUIRY("Balance inquiry"),
        CASH_WITHDRAWAL("Cash withdrawal"),
        UNKNOWN("Unrecognized transaction");

        private final String description;

        EventType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

