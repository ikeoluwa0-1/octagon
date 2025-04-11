package com.coralpay.octoplus.repository;


import com.coralpay.octoplus.model.FinancialInstitution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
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
    Page<FinancialInstitution> searchInstitution(@Param("name") String name,
                                      @Param("bin") String bin,
                                      @Param("institutionCode") String firstname,
                                      Pageable pageable);

    @Query("SELECT f FROM FinancialInstitution f " +
            "WHERE ((:name IS NULL) OR (:name IS NOT NULL AND f.name = :name)) " +
            "AND ((:bin IS NULL) OR (:bin IS NOT NULL AND f.bin = :bin)) " +
            "AND ((:institutionCode IS NULL) OR (:institutionCode IS NOT NULL AND f.institutionCode = :institutionCode)) " +
            "ORDER BY f.id")
    List<FinancialInstitution> listInstitution(@Param("name") String name,
                                               @Param("bin") String bin,
                                               @Param("institutionCode") String institutionCode);

}

