package com.coralpay.octoplus.util;

import com.coralpay.octoplus.model.ResponseHeader;

public class ResponseUtil {
    public static ResponseHeader createResponseHeader(String responseCode, String responseMessage) {
        return new ResponseHeader(responseCode, responseMessage);
    }
}
