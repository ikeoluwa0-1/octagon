package com.coralpay.octoplus.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateVelocityProfileDto {
    private Long id;
    private String name;
    private Long usageLimit;
    private Boolean active;
    private Boolean approvalsOnly;
    private Boolean scopeCard;
    private Boolean scopeAccount;
    private Boolean validOnPurchase;
    private Boolean validOnWithdrawal;
    private Boolean validOnTransfer;
    private Boolean validOnCredit;
    private String currencyCode;
    private Long amountLimit;
    private Long numberOfDays;
    private Boolean scopeMonthly;
    private Boolean scopeDaily;


}
