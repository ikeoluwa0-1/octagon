package com.coralpay.jcard.util;

import com.coralpay.jcard.model.ResponseHeader;

public class ResponseUtil {
    public static ResponseHeader createResponseHeader(String responseCode, String responseMessage) {
        return new ResponseHeader(responseCode, responseMessage);
    }
}
