package com.coralpay.jcard.model;


import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
@Entity
@Table
public class CardHolder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
        private Long realId;
        private boolean active;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private String state;
        private Long issuerId;
}
