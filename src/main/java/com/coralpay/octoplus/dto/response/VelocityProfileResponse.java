package com.coralpay.octoplus.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class VelocityProfileResponse {
        private String responseCode;
        private String responseMessage;
        private Long id;
        private Long jcardVelocityProfileId;
        private Long institutionId;
        private LocalDateTime createdDate;
        private LocalDateTime updatedDate;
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
        private String errors;
        private String error;
        private List<CardProductResponse> cardProducts;
        private List<VelocityProfileResponse> velocityProfiles;

        public static VelocityProfileResponse fromCodeAndDescription(String code, String description) {
                VelocityProfileResponse velocityProfileResponse = new VelocityProfileResponse();
                velocityProfileResponse.setResponseCode(code);
                velocityProfileResponse.setResponseMessage(description);
                return velocityProfileResponse;
        }

        public VelocityProfileResponse() {}

        public VelocityProfileResponse(Long id, String name) {
                this.id = id;
                this.name = name;
        }
}
