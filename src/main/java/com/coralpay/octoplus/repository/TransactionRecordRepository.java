package com.coralpay.octoplus.repository;

import com.coralpay.octoplus.enums.AccountType;
import com.coralpay.octoplus.enums.EventType;
import com.coralpay.octoplus.enums.Status;
import com.coralpay.octoplus.model.TransactionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {
    Optional<TransactionRecord> findByRrn(String rrn);
    @Query("SELECT t FROM TransactionRecord t " +
            "WHERE (:institutionId IS NULL OR t.institutionId = :institutionId) " +
            "AND (:accountType IS NULL OR t.accountType = :accountType) " +
            "AND (:token IS NULL OR t.token = :token) " +
            "AND (:cardNo IS NULL OR t.cardNo = :cardNo) " +
            "AND (:eventType IS NULL OR t.eventType = :eventType) " +
            "AND (:stan IS NULL OR t.stan = :stan) " +
            "AND (:status IS NULL OR t.status = :status) " +
            "AND (:rrn IS NULL OR t.rrn = :rrn) " +
            "AND (:startDate IS NULL OR t.createdAt >= :startDate) " +
            "AND (:endDate IS NULL OR t.createdAt <= :endDate)")
    Page<TransactionRecord> searchTransactions(
            @Param("institutionId") Long institutionId,
            @Param("accountType") AccountType accountType,
            @Param("token") String token,
            @Param("cardNo") String cardNo,
            @Param("eventType") EventType eventType,
            @Param("stan") String stan,
            @Param("status") Status status,
            @Param("rrn") String rrn,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    @Query(value = "CALL GetAllTransactionRecords(:institutionId, :accountType, :token, :cardNo, :eventType, :stan, :status, :rrn, :startDate, :endDate, :offset, :pageSize)",
            nativeQuery = true)
    List<Object[]> getFilteredTransactionRecords(
            @Param("institutionId") Long institutionId,
            @Param("accountType") String accountType,
            @Param("token") String token,
            @Param("cardNo") String cardNo,
            @Param("eventType") String eventType,
            @Param("stan") String stan,
            @Param("status") String status,
            @Param("rrn") String rrn,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
}

