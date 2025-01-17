package com.coralpay.octoplus.enums;

public enum AccountType {
    DEFAULT("Default - unspecified"),
    SAVINGS("Savings account"),
    CHEQUING("Chequing account"),
    UNIVERSAL("Universal account"),
    INVESTMENT("Investment account"),
    UNKNOWN("Unknown account");

    private final String description;

    AccountType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
