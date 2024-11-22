package com.coralpay.jcard.model;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class CardHolder {
        private int id;
        private String realId;
        private boolean active;
        private LocalDate startDate;
        private LocalDate endDate;
        private String honorific;
        private String gender;
        private String firstName;
        private String lastName;
        private String state;
        private int issuerId;
}
