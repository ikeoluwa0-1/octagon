package com.coralpay.octoplus.dto.request;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Acceptor {
    private String name;
    private String address;
    private String postalCode;
    private String city;
    private String state;
    private String country;
    private String mid;
    private String tid;
}
