package com.coralpay.octoplus.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

    public class DbUtil {

        public static Long toLong(Object obj) {
            if (obj == null || String.valueOf(obj).trim().isEmpty()) {
                return null;
            }
            if (obj instanceof BigInteger) {
                return ((BigInteger) obj).longValue();
            } else if (obj instanceof Number) {
                return ((Number) obj).longValue();
            } else {
                try {
                    return Long.valueOf(String.valueOf(obj));
                } catch (NumberFormatException e) {
                    System.err.println("Invalid input for Long conversion: " + obj);
                    throw e;
                }
            }
        }

        public static String toString(Object obj) {
            return obj != null ? String.valueOf(obj) : null;
        }

        public static BigDecimal toBigDecimal(Object obj) {
            return obj instanceof BigDecimal ? (BigDecimal) obj : null;
        }

        public static LocalDateTime toLocalDateTime(Object obj) {
            if (obj instanceof Timestamp) {
                return ((Timestamp) obj).toLocalDateTime();
            }
            return null;
        }

        /**
         * Converts an Object to a Date.
         * This method checks the type of the object and converts it appropriately.
         *
         * @param obj the object to be converted to a Date
         * @return the converted Date or null if the input is null
         */


        public static OffsetDateTime toOffsetDateTime(Object value) {
            if (value == null) {
                return null;
            }
            if (value instanceof java.sql.Timestamp) {
                return ((java.sql.Timestamp) value).toInstant().atOffset(ZoneOffset.UTC);
            }
            if (value instanceof String) {
                return OffsetDateTime.parse((String) value);
            }
            throw new IllegalArgumentException("Unsupported object type for OffsetDateTime conversion: " + value.getClass().getName());
        }


        public static Boolean toBoolean(Object obj) {
            if (obj == null) {
                return null;
            }
            if (obj instanceof Boolean) {
                return (Boolean) obj;
            }
            if (obj instanceof Number) {
                return ((Number) obj).intValue() != 0;  // Non-zero numbers are treated as true
            }
            String str = obj.toString().trim().toLowerCase();
            if ("true".equals(str) || "1".equals(str) || "yes".equals(str) || "y".equals(str)) {
                return true;
            }
            if ("false".equals(str) || "0".equals(str) || "no".equals(str) || "n".equals(str)) {
                return false;
            }
            throw new IllegalArgumentException("Unsupported object value for boolean conversion: " + obj);
        }
    }
