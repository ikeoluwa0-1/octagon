package com.coralpay.octoplus.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
    public class GetCardsRequest {
    private LocalDateTime startEmbossingDate;
    private LocalDateTime endEmbossingDate;
    private Long limit;
    private Long offset;
}
