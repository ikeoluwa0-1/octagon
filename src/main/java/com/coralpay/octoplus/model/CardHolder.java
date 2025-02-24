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
        private String startDate;
        private String endDate;
        private String honorific;
        private String gender;
        private String firstName;
        private String middleName;
        private String lastName;
        private String state;
        private Long issuerId;
        private String email;
        private String address1;
        private String country;
        private String birthDate;
        private String phone;
}
