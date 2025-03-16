package com.coralpay.octoplus.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardFeeRequest {
    private Long id;
    private String name;
    private String type;
    private BigDecimal amount;
    private String startDate;
    private String endDate;
    private BigDecimal startAmount;
    private BigDecimal endAmount;
}