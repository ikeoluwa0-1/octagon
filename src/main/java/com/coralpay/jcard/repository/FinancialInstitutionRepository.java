package com.coralpay.jcard.repository;


import com.coralpay.jcard.model.FinancialInstitution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

public interface FinancialInstitutionRepository extends JpaRepository<FinancialInstitution, Long> {

    // Retrieve FinancialInstitution by BIN (Bank Identification Number)
    Optional<FinancialInstitution> findByBin(String bin);

    // Additional methods to query FinancialInstitution based on other criteria can be added here
    Optional<FinancialInstitution> findByName(String name);

    FinancialInstitution findByInstitutionCode(String institutionCode);

    FinancialInstitution findFinancialInstitutionById(Long id);

    @Query("SELECT f FROM FinancialInstitution f " +
            "WHERE ((:name IS NULL) OR (:name IS NOT NULL AND f.name = :name)) "+
            "AND ((:bin IS NULL) OR (:bin IS NOT NULL AND f.bin = :bin)) " +
            "AND ((:institutionCode IS NULL) OR (:institutionCode IS NOT NULL AND f.institutionCode = :institutionCode))")
    Page<FinancialInstitution> searchInstitution(@Param("name") String merchantId,
                                      @Param("bin") String username,
                                      @Param("institutionCode") String firstname,
                                      Pageable pageable);

    //Retrieve Financial Institution by provided Client ID ()
    Optional<FinancialInstitution> findByClientId(String clientId);
}

