package com.coralpay.octoplus.service;

import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.response.MailResponse;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.util.LoggerUtility;
import com.coralpay.octoplus.util.RestClient;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@SuppressWarnings("ALL")
@Service
@RequiredArgsConstructor
public class MailService {

    private final RestClient restClient;
    @Value("${mail.fromName}")
    private String fromName;
    @Value("${mail.url}")
    private String emailUrl;


    public Response sendOtpEmail(String to, String toName, String subject, String htmlTemplate) {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("To", to);
            jsonObject.put("ToName", toName);
            jsonObject.put("FromName", fromName);
            jsonObject.put("Body", htmlTemplate);
            jsonObject.put("Subject", subject);

            LoggerUtility.logInfo("MailService", "The mail request is: " + jsonObject);

            MailResponse apiResponse = restClient.sendOtp(String.valueOf(jsonObject), emailUrl);
            if (apiResponse != null && apiResponse.getResponseCode() != null && !apiResponse.getResponseMessage().isEmpty()) {
                LoggerUtility.logInfo("MailService", "The mail response: " + apiResponse);
                return new Response(apiResponse.getResponseCode(), apiResponse.getResponseMessage());
            } else {
                return new Response(ResponseCode.GENERAL_ERROR, "Failed to send email.");
            }
        } catch (Exception e) {
            LoggerUtility.logInfo("MailService", "Error encountered while sending email: " + e.getMessage());
            e.printStackTrace();
            return new Response(ResponseCode.FAILED, "Unable to send email");
        }
    }
}