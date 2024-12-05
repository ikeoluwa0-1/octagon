package com.coralpay.octoplus.model;

import lombok.Data;

import javax.persistence.Embeddable;

@Embeddable
@Data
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
