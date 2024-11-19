package com.coralpay.jcard.model;


import jakarta.persistence.*;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
@Entity
@Table
public class FinancialInstitution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String bin; // BIN (first 6–8 digits of the card number)

    @Column(nullable = false)
    private String name; // Name of the institution

    @Column(nullable = false)
    private String clientId; // ClientID of the institution

    @Column(nullable = false)
    private String clientSecret; // Client Secret of the institution

    @Column(nullable = false)
    private String institutionCode; // Code of the institution

    // Additional fields as needed
    @Column
    private String country;

    @Column
    private String contactDetails;

    private Boolean status;

    private String webhookUrl;
}
