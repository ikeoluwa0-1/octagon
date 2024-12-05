package com.coralpay.octoplus.util;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class LoggerUtility {

    public static void logInfo (String method, String message) {
        String logEntry = String.format(" %s | Method: %s | Message: %s%n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss SSS")), method, message);
        log.info(logEntry);
    }

    public static void logError (String method, String message) {
        String logEntry = String.format(" %s | Method: %s | Message: %s%n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss SSS")), method, message);
        log.error(logEntry);
    }

    public static void logDebug (String method, String message) {
        String logEntry = String.format(" %s | Method: %s | Message: %s%n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss SSS")), method, message);
        log.debug(logEntry);
    }

    public static void logWarn (String method, String message) {
        String logEntry = String.format(" %s | Method: %s | Message: %s%n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss SSS")), method, message);
        log.warn(logEntry);
    }

    public static void logTrace (String method, String message) {
        String logEntry = String.format(" %s | Method: %s | Message: %s%n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss SSS")), method, message);
        log.trace(logEntry);
    }


}
