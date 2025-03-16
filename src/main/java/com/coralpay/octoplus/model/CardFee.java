package com.coralpay.octoplus.model;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString(exclude = "feeProducts")
@Entity
@Table
public class CardFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long jcardCardFeeId;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private String name;
    private String type;
    private BigDecimal amount;
    private String startDate;
    private String endDate;
    private BigDecimal startAmount;
    private BigDecimal endAmount;

    @OneToMany(mappedBy = "cardFee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FeeProduct> feeProducts = new ArrayList<>();
}
