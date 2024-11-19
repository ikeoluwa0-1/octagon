package com.coralpay.jcard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MetaData {
    private String riskScore;
    @JsonProperty(value = "3DSData")
    private String threeDSData;
}
