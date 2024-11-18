package com.coralpay.jcard.repository;


import com.coralpay.jcard.model.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;


public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {

}
