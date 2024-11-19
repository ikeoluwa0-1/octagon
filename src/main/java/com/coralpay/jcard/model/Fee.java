package com.coralpay.jcard.model;


import com.coralpay.jcard.enums.FeeType;
import jakarta.persistence.*;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
@Entity
@Table
public class Fee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String currency;
    private String amount;

    @Enumerated(EnumType.STRING)
    private FeeType type;
}
