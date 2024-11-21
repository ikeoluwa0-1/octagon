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
public class CardProduct {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private String name;
        private LocalDateTime endDate;
        private LocalDateTime startDate;
        private boolean active;
        private String bin;
        private int panLength;
}
