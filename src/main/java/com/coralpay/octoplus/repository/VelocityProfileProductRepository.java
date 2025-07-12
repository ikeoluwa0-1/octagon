package com.coralpay.octoplus.repository;

import com.coralpay.octoplus.model.CardProduct;
import com.coralpay.octoplus.model.VelocityProfile;
import com.coralpay.octoplus.model.VelocityProfileProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VelocityProfileProductRepository extends JpaRepository<VelocityProfileProduct, Long> {


        boolean existsByCardProductIdAndVelocityProfileId(Long cardProductId, Long velocityProfileId);

        List<VelocityProfileProduct> findByCardProductAndVelocityProfileIn(CardProduct cardProduct, List<VelocityProfile> velocityProfiles);

        @Modifying
        @Query("DELETE FROM VelocityProfileProduct fp WHERE fp.cardProduct = :cardProductId AND fp.velocityProfile IN :velocityProfileIds")
        void deleteByCardProductIdAndVelocityProfileIdIn(@Param("cardProductId") Long cardProductId,
                                                 @Param("velocityProfileIds") List<Long> velocityProfileIds);

        boolean existsByCardProductAndVelocityProfile(CardProduct cardProduct, VelocityProfile velocityProfile);

        int deleteByCardProductAndVelocityProfileIn(CardProduct cardProduct, List<VelocityProfile> velocityProfiles);
}
