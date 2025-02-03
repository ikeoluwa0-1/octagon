package com.coralpay.octoplus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Entity
@Table
public class FinancialInstitution extends CoreEntity{

    @Column(nullable = false, unique = true)
    private String bin; // BIN (first 6–8 digits of the card number)
    @Column(nullable = false)
    private String name; // Name of the institution
    @Column(nullable = false)
    private String institutionCode;
    private String country;
    private String contactName;
    private String contactEmail;
    private String contactPhoneNumber;
    private String contactAddress;
    private String webhookUrl;
    private String authKey;
}
