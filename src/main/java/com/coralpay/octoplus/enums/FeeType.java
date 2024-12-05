package com.coralpay.octoplus.enums;


public enum FeeType {
    ISSUER("Issuer fee"),
    ACQUIRER("Acquirer fee"),
    TRANSACTION("Transaction fee"),
    SETTLEMENT("Settlement fee");

    private final String description;

    FeeType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
