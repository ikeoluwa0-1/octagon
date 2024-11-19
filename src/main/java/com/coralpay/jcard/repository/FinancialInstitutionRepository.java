package com.coralpay.jcard.repository;


import com.coralpay.jcard.model.FinancialInstitution;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

public interface FinancialInstitutionRepository extends JpaRepository<FinancialInstitution, Long> {

    // Retrieve FinancialInstitution by BIN (Bank Identification Number)
    Optional<FinancialInstitution> findByBin(String bin);

    // Additional methods to query FinancialInstitution based on other criteria can be added here
    Optional<FinancialInstitution> findByName(String name);

    //Retrieve Financial Institution by provided Client ID ()
    Optional<FinancialInstitution> findByClientId(String clientId);
}

