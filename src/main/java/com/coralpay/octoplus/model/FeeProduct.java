package com.coralpay.octoplus.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@Data
@Entity
@Table
public class FeeProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

    @ManyToOne
    @JoinColumn(name = "card_product_id", nullable = false)
    private CardProduct cardProduct;

    @ManyToOne
    @JoinColumn(name = "card_fee_id", nullable = false)
    private CardFee cardFee;

    public FeeProduct() {}

    public FeeProduct(CardProduct cardProduct, CardFee cardFee) {
        this.cardProduct = cardProduct;
        this.cardFee = cardFee;
    }
}
