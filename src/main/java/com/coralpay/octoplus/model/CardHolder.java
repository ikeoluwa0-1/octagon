package com.coralpay.octoplus.model;

import lombok.*;

import java.time.LocalDate;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class CardHolder {
        private Long id;
        private String realId;
        private boolean active;
        private LocalDate startDate;
        private LocalDate endDate;
        private String honorific;
        private String gender;
        private String firstName;
        private String lastName;
        private String state;
        private Long issuerId;
}
