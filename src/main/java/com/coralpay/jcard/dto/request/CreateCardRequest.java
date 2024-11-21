package com.coralpay.jcard.dto.request;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateCardRequest {
    private String cardHolder;
    private String cardProduct;
    private String bin;
    private String expiration;
    private String serviceCode;
    private String embossingName;
    private boolean virtual;
}



