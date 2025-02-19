package com.coralpay.octoplus.model;

import lombok.*;

import java.time.LocalDate;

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
        private String email;
        private String address1;
        private String country;
        private LocalDate birthDate;
        private String phone;
}
