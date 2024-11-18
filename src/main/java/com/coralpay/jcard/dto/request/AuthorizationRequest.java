package com.coralpay.jcard.dto.request;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthorizationRequest {
    private String id;
    private String groupId;
    private String localDate;
    private String captureDate;
    private String token;
    private String cardNo;
    private String stan;
    private String rrn;
    private String amount;
    private int currency;
    private List<Fee> fees;
    private Acceptor acceptor;
    private boolean forcePost;
    private String accountType;
    private String eventType;

    public static class Acceptor {
        private String name;
        private String city;
        private String state;
        private String country;
        private String mid;
        private String tid;
    }

    public static class Fee {
        private int currency;
        private String amount;
        private String type;
    }
}