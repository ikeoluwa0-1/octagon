package com.coralpay.jcard.repository;

import com.coralpay.jcard.dto.request.CreateCardRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardManagementRepository extends JpaRepository<CreateCardRequest, Long> {
}
