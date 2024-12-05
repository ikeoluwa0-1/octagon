package com.coralpay.octoplus.constants;

public class ResponseCode {

    // Response Codes
    public static final String SUCCESSFUL = "0000";
    public static final String APPROVED_PARTIAL = "0002";
    public static final String APPROVED_VIP = "0003";
    public static final String BAD_REQUEST = "0006";
    public static final String GENERAL_ERROR = "0009";
    public static final String FAILED ="0004";
    public static final String DUPLICATE_OR_CONFLICT = "0094";
    public static final String UNAUTHORIZED = "0401";

    // CreateCardRequest-related Error Codes
    public static final String HONOR_WITH_IDENTIFICATION = "0001";
    public static final String CARD_EXPIRED = "1001";
    public static final String CARD_SUSPICIOUS = "1002";
    public static final String CONTACT_ACQUIRER = "1003";
    public static final String RESTRICTED_CARD = "1004";
    public static final String CONTACT_ACQUIRER_SECURITY = "1005";
    public static final String ALLOWABLE_PIN_TRIES_EXCEEDED = "1006";
    public static final String REFER_TO_CARD_ISSUER = "1007";
    public static final String REFER_TO_CARD_ISSUER_SPECIAL_CONDITIONS = "1008";
    public static final String INVALID_CARD_ACCEPTOR = "1009";
    public static final String INVALID_CARD_NUMBER = "1011";
    public static final String PIN_DATA_REQUIRED = "1012";
    public static final String UNACCEPTABLE_FEE = "1013";
    public static final String NO_ACCOUNT_TYPE_REQUESTED = "1014";
    public static final String REQUESTED_FUNCTION_NOT_SUPPORTED = "1015";
    public static final String NOT_SUFFICIENT_FUNDS = "1016";
    public static final String INCORRECT_PIN = "1017";
    public static final String PREVIOUSLY_REVERSED = "1018";
    public static final String FURTHER_ACTIVITY_PREVENTS_REVERSAL = "1019";
    public static final String FURTHER_ACTIVITY_PREVENTS_VOID = "1020";
    public static final String ORIGINAL_TRANSACTION_VOIDED = "1021";

    // Invalid & Configuration Error Codes
    public static final String MISSING_FIELDS = "1802";
    public static final String EXTRA_FIELDS_EXIST = "1803";
    public static final String INVALID_CARD_NUMBER_2 = "1804";
    public static final String CARD_NOT_ACTIVE = "1806";
    public static final String CARD_NOT_CONFIGURED = "1808";
    public static final String INVALID_AMOUNT = "1810";
    public static final String SYSTEM_ERROR_DATABASE = "1811";
    public static final String SYSTEM_ERROR_TRANSACTION = "1812";
    public static final String CARDHOLDER_NOT_ACTIVE = "1813";
    public static final String CARDHOLDER_NOT_CONFIGURED = "1814";
    public static final String CARDHOLDER_EXPIRED = "1815";
    public static final String ORIGINAL_NOT_FOUND = "1816";
    public static final String USAGE_LIMIT_REACHED = "1817";
    public static final String CONFIGURATION_ERROR = "1818";
    public static final String INVALID_TERMINAL = "1819";
    public static final String INACTIVE_TERMINAL = "1820";
    public static final String INVALID_MERCHANT = "1821";
    public static final String DUPLICATE_ENTITY = "1822";
    public static final String INVALID_ACQUIRER = "1823";


    public static String getDescription(String code) {
        switch (code) {
            case SUCCESSFUL: return "Transaction Approved";
            case APPROVED_PARTIAL: return "Approved for partial amount";
            case APPROVED_VIP: return "Approved (VIP)";
            case HONOR_WITH_IDENTIFICATION: return "Honor with identification";
            case CARD_EXPIRED: return "CreateCardRequest Expired";
            case CARD_SUSPICIOUS: return "CreateCardRequest Suspicious";
            case CONTACT_ACQUIRER: return "Contact acquirer";
            case RESTRICTED_CARD: return "Restricted card";
            case CONTACT_ACQUIRER_SECURITY: return "Contact Acquirer Security";
            case ALLOWABLE_PIN_TRIES_EXCEEDED: return "Allowable PIN tries exceeded";
            case REFER_TO_CARD_ISSUER: return "Refer to card issuer";
            case REFER_TO_CARD_ISSUER_SPECIAL_CONDITIONS: return "Refer to card issuer - special conditions";
            case INVALID_CARD_ACCEPTOR: return "Invalid card acceptor";
            case INVALID_CARD_NUMBER: return "Invalid card number";
            case PIN_DATA_REQUIRED: return "PIN data required";
            case UNACCEPTABLE_FEE: return "Unacceptable fee";
            case NO_ACCOUNT_TYPE_REQUESTED: return "No account of type requested";
            case REQUESTED_FUNCTION_NOT_SUPPORTED: return "Requested function not supported";
            case NOT_SUFFICIENT_FUNDS: return "Not Sufficient Funds";
            case INCORRECT_PIN: return "Incorrect PIN";
            case PREVIOUSLY_REVERSED: return "Previously Reversed";
            case FURTHER_ACTIVITY_PREVENTS_REVERSAL: return "Further activity prevents reversal";
            case FURTHER_ACTIVITY_PREVENTS_VOID: return "Further activity prevents void";
            case ORIGINAL_TRANSACTION_VOIDED: return "Original transaction has been voided";
            case MISSING_FIELDS: return "Missing fields";
            case EXTRA_FIELDS_EXIST: return "Extra fields exist";
            case INVALID_CARD_NUMBER_2: return "Invalid card number";
            case CARD_NOT_ACTIVE: return "CreateCardRequest not active";
            case CARD_NOT_CONFIGURED: return "CreateCardRequest not configured";
            case INVALID_AMOUNT: return "Invalid amount";
            case SYSTEM_ERROR_DATABASE: return "System Error, Database";
            case SYSTEM_ERROR_TRANSACTION: return "System Error, Transaction";
            case CARDHOLDER_NOT_ACTIVE: return "Cardholder not active";
            case CARDHOLDER_NOT_CONFIGURED: return "Cardholder not configured";
            case CARDHOLDER_EXPIRED: return "Cardholder expired";
            case ORIGINAL_NOT_FOUND: return "Original not found";
            case USAGE_LIMIT_REACHED: return "Usage Limit Reached";
            case CONFIGURATION_ERROR: return "Configuration error";
            case INVALID_TERMINAL: return "Invalid terminal";
            case INACTIVE_TERMINAL: return "Inactive terminal";
            case INVALID_MERCHANT: return "Invalid merchant";
            case DUPLICATE_ENTITY: return "Duplicate entity";
            case INVALID_ACQUIRER: return "Invalid Acquirer";
            case BAD_REQUEST: return "Bad Request";
            case GENERAL_ERROR: return "General Error";
            case FAILED: return "Failed";
            case DUPLICATE_OR_CONFLICT: return "Duplicate or conflict";
            case UNAUTHORIZED: return "Unauthorized";
            default: return "Unknown response code";
        }
    }
}
