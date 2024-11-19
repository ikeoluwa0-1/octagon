package com.coralpay.jcard.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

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
    private String name;
    @Column(nullable = false)
    private String institutionCode;
    private String country;
    private String contactDetails;
    private String webhookUrl;
    private String clientId;
    private String clientSecret;
}
