package com.coralpay.octoplus.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardFeeResponse {
        private String responseCode;
        private String responseMessage;
        private Long id;
        private String name;
        private String type;
        private BigDecimal amount;
        private String startDate;
        private String endDate;
        private BigDecimal startAmount;
        private BigDecimal endAmount;
        private Boolean isActive;
        private LocalDateTime createdDate;
        private List<CardProductResponse> cardProducts;
        private List<CardFeeResponse> cardFeeResponses;

        public static CardFeeResponse fromCodeAndDescription(String code, String description) {
                CardFeeResponse cardFeeResponse = new CardFeeResponse();
                cardFeeResponse.setResponseCode(code);
                cardFeeResponse.setResponseMessage(description);
                return cardFeeResponse;
        }

        public CardFeeResponse() {}

        public CardFeeResponse(Long id, String name) {
                this.id = id;
                this.name = name;
        }
}
