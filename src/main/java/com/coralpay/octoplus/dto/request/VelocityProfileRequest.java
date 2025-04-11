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
public class VelocityProfileRequest {
    private Long id;
    private Long institutionId;
    private String name;
    private Long usageLimit;
    private boolean active;
    private boolean approvalsOnly;
    private boolean scopeCard;
    private boolean scopeAccount;
    private boolean validOnPurchase;
    private boolean validOnWithdrawal;
    private boolean validOnTransfer;
    private boolean validOnCredit;
    private String currencyCode;
    private Long amountLimit;
    private Long numberOfDays;
    private boolean scopeMonthly;
    private boolean scopeDaily;


}
