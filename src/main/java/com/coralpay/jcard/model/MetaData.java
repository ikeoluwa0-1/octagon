package com.coralpay.jcard.model;


import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class MetaData {
    private String riskScore;
    private String threeDSData; // Replace "3DSData" with a Java-friendly name.
}
