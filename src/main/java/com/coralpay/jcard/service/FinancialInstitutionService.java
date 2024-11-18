package com.coralpay.jcard.service;

import com.coralpay.jcard.model.FinancialInstitution;
import com.coralpay.jcard.repository.FinancialInstitutionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FinancialInstitutionService {

    @Autowired
    private FinancialInstitutionRepository financialInstitutionRepository;

    public FinancialInstitution getFinancialInstitutionByBin(String bin) {
        return financialInstitutionRepository.findByBin(bin)
                .orElseThrow(() -> new RuntimeException("Financial institution not found for BIN: " + bin));  // Assumes you have a method in the repo to find by BIN
    }
}
