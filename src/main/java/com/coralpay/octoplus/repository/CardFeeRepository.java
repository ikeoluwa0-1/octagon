package com.coralpay.octoplus.repository;


import com.coralpay.octoplus.model.CardFee;
import com.coralpay.octoplus.model.CardProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository

public interface CardFeeRepository extends JpaRepository<CardFee, Long> {

    Optional<CardFee> findByName(String name);

    CardFee findCardFeeById(Long id);

    @Query("SELECT c.jcardCardFeeId FROM CardFee c WHERE c.id = :id")
    Long findJcardCardFeeIdById(Long id);

    @Query("SELECT f FROM CardFee f " +
            "WHERE ((:name IS NULL) OR (:name IS NOT NULL AND f.name = :name)) "+
            "AND ((:type IS NULL) OR (:type IS NOT NULL AND f.type = :type)) " +
            "AND ((:amount IS NULL) OR (:amount IS NOT NULL AND f.amount = :amount))")
    Page<CardFee> searchCardFee(@Param("name") String name,
                                      @Param("type") String type,
                                      @Param("amount") BigDecimal amount,
                                      Pageable pageable);

    @Query("SELECT fp.cardProduct FROM FeeProduct fp WHERE fp.cardFee.id = :feeId")
    List<CardProduct> findCardProductsByFeeId(@Param("feeId") Long feeId);

}

