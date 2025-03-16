package com.coralpay.octoplus.repository;

import com.coralpay.octoplus.model.CardFee;
import com.coralpay.octoplus.model.CardProduct;
import com.coralpay.octoplus.model.FeeProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeProductRepository extends JpaRepository<FeeProduct, Long> {


        boolean existsByCardProductIdAndCardFeeId(Long cardProductId, Long cardFeeId);

        List<FeeProduct> findByCardProductAndCardFeeIn(CardProduct cardProduct, List<CardFee> cardFees);

        @Modifying
        @Query("DELETE FROM FeeProduct fp WHERE fp.cardProduct = :cardProductId AND fp.cardFee IN :cardFeeIds")
        void deleteByCardProductIdAndCardFeeIdIn(@Param("cardProductId") Long cardProductId,
                                                 @Param("cardFeeIds") List<Long> cardFeeIds);

        boolean existsByCardProductAndCardFee(CardProduct cardProduct, CardFee cardFee);

        int deleteByCardProductAndCardFeeIn(CardProduct cardProduct, List<CardFee> cardFees);
}
