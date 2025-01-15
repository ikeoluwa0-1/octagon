package com.coralpay.octoplus.enums;

public enum EventType {

        AUTH_PURCHASE("100.00"),
        AUTH_CASH_WITHDRAWAL("100.01"),
        AUTH_VOID("100.02"),
        AUTH_CASHBACK("100.09"),
        AUTH_REFUND("100.20"),
        BALANCE_INQUIRY("100.30"),
        AUTH_ADVICE("120.00"),
        AUTH_REFUND_ADVICE("120.20"),
        FINANCIAL_PURCHASE("200.00"),
        FINANCIAL_CASH_WITHDRAWAL("200.01"),
        FINANCIAL_VOID("200.02"),
        FINANCIAL_CASHBACK("200.09"),
        FINANCIAL_REFUND("200.20"),
        FINANCIAL_ADVICE("220.00"),
        FINANCIAL_REFUND_ADVICE("220.20"),
        DEPOSIT("200.21"),
        TRANSFER("200.40"),
        PRESENTMENT("240.00"),
        REFUND_PRESENTMENT("240.20"),
        REVERSAL("420.xx"),
        CARD_ACTIVATE("304.72"),
        CARD_DEACTIVATE("304.7S"),
        PIN_CHANGE("600.70"),
        CARD_BLOCK("600.73"),
        CARD_UNBLOCK("600.74"),
        UNKNOWN("?");

        private final String code;

        EventType(String code) {
                this.code = code;
        }

        public String getCode() {
                return code;
        }

        /**
         * Returns the enum equivalent of the Event Type code
         *
         * @param code
         * @return EventType
         */

        public static EventType getEventTypeFromCode(String code) {
                for (EventType eventType : EventType.values()) {
                        if (eventType.code.equals(code)) {
                                return eventType;
                        }
                }
                return UNKNOWN;
        }

        /**
         * Returns the string equivalent of the Event Type
         *
         * @param eventType
         * @return String
         */
        public static String getEventTypeString(EventType eventType) {
                return eventType.name();
        }

        /**
         * Returns the code equivalent of the Event Type
         *
         * @param eventType
         * @return String
         */
        public static String getEventTypeCode(EventType eventType) {
                return eventType.getCode();
        }
}
