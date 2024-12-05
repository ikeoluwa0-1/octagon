package com.coralpay.octoplus.model;


import com.coralpay.octoplus.enums.FeeType;
import lombok.*;

import javax.persistence.*;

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
