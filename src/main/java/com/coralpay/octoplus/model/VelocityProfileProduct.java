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
public class VelocityProfileProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime createdDate;

    @ManyToOne
    @JoinColumn(name = "card_product_id", nullable = false)
    private CardProduct cardProduct;

    @ManyToOne
    @JoinColumn(name = "velocity_profile_id", nullable = false)
    private VelocityProfile velocityProfile;

    public VelocityProfileProduct() {}

    public VelocityProfileProduct(CardProduct cardProduct, VelocityProfile velocityProfile) {
        this.cardProduct = cardProduct;
        this.velocityProfile = velocityProfile;
    }
}
