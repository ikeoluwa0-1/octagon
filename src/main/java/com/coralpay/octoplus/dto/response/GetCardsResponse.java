package com.coralpay.octoplus.dto.response;

import com.coralpay.octoplus.model.Card;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetCardsResponse {
        private String responseCode;
        private String responseMessage;
        private Long total;
        private Long limit;
        private Long offset;

        @JsonProperty("data")
        private List<Card> data;

        public static GetCardsResponse fromCodeAndDescription(String code, String description) {
                GetCardsResponse getCardsResponse = new GetCardsResponse();
                getCardsResponse.setResponseCode(code);
                getCardsResponse.setResponseMessage(description);
                return getCardsResponse;
        }
}
