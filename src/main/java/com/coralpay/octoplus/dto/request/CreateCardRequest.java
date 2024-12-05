package com.coralpay.octoplus.dto.request;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateCardRequest {
    private String cardHolder;
    private String cardProduct;
    private String bin;
    private String expiration;
    private String serviceCode;
    private String embossingName;
    private boolean virtual;
}



