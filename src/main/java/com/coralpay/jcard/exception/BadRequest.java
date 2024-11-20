package com.coralpay.jcard.exception;

import com.coralpay.jcard.model.ResponseHeader;
import lombok.Getter;

@Getter
public class BadRequest extends RuntimeException {
    private final ResponseHeader responseHeader;
    private final ErrorContext context;

    public BadRequest(ResponseHeader responseHeader, ErrorContext context) {
        this.responseHeader = responseHeader;
        this.context = context;
    }

    public enum ErrorContext {
        AUTHENTICATE,
        TRANSACTION
    }
}
