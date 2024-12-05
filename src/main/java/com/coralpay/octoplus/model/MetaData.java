package com.coralpay.octoplus.model;


import lombok.Data;

import javax.persistence.Embeddable;

@Embeddable
@Data
public class MetaData {
    private String riskScore;
    private String threeDSData; // Replace "3DSData" with a Java-friendly name.
}
