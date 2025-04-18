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

import java.math.BigDecimal;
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
            "AND ((:first8 IS NOT NULL AND :last4 IS NOT NULL AND t.cardNo LIKE CONCAT(:first8, '%', :last4)) OR (:first8 IS NULL OR :last4 IS NULL))" +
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
            @Param("first8") String first8,
            @Param("last4") String last4,
            @Param("eventType") EventType eventType,
            @Param("stan") String stan,
            @Param("status") Status status,
            @Param("rrn") String rrn,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    @Query(value = "CALL GetAllTransactionRecords(:institutionId, :accountType, :token, :first8, :last4, :eventType, :stan, :status, :rrn, :startDate, :endDate)",
            nativeQuery = true)
    List<Object[]> getFilteredTransactionRecords(
            @Param("institutionId") Long institutionId,
            @Param("accountType") String accountType,
            @Param("token") String token,
            @Param("first8") String first8,
            @Param("last4") String last4,
            @Param("eventType") String eventType,
            @Param("stan") String stan,
            @Param("status") String status,
            @Param("rrn") String rrn,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);


    @Query("SELECT SUM(t.transactionAmount) FROM TransactionRecord t " +
            "WHERE t.createdAt >= :date " +
            "AND (:institutionId IS NULL OR t.institutionId = :institutionId) " +
            "AND t.status = 'SUCCESSFUL'")
    BigDecimal getTotalSuccessfulToday(@Param("date")LocalDateTime date,
                                       @Param("institutionId")Long institutionId);

    @Query("SELECT SUM(t.transactionAmount) FROM TransactionRecord t " +
            "WHERE t.createdAt >= :date " +
            "AND (:institutionId IS NULL OR t.institutionId = :institutionId) " +
            "AND t.status = 'FAILED'")
    BigDecimal getTotalFailedToday(@Param("date")LocalDateTime date,
                                   @Param("institutionId")Long institutionId);


    @Query("SELECT COUNT(t) FROM TransactionRecord t " +
            "WHERE t.createdAt >= :date " +
            "AND (:institutionId IS NULL OR t.institutionId = :institutionId) " +
            "AND t.status = 'SUCCESSFUL'")
    Long getSuccessfulTodayCount(@Param("date")LocalDateTime date,
                                 @Param("institutionId")Long institutionId);

    @Query("SELECT COUNT(t) FROM TransactionRecord t " +
            "WHERE t.createdAt >= :date " +
            "AND (:institutionId IS NULL OR t.institutionId = :institutionId) " +
            "AND t.status = 'FAILED' ")
    Long getFailedTodayCount(@Param("date")LocalDateTime date,
                             @Param("institutionId")Long institutionId);


    @Query("SELECT SUM(t.transactionAmount) FROM TransactionRecord t " +
            "WHERE FUNCTION('DAYOFWEEK', t.createdAt) = :day " +
            "AND t.status = 'SUCCESSFUL'" +
            "AND (:institutionId IS NULL OR t.institutionId = :institutionId) " +
            "AND t.createdAt BETWEEN :startOfWeek AND :endOfWeek")
    BigDecimal sumAmountByDayOfWeekAndStatus(@Param("day")int day,
                                             @Param("startOfWeek") LocalDateTime startOfWeek,
                                             @Param("endOfWeek") LocalDateTime endOfWeek,
                                             @Param("institutionId")Long institutionId);

    @Query("SELECT SUM(t.transactionAmount) FROM TransactionRecord t " +
            "WHERE CEIL(DAYOFMONTH(t.createdAt) / 7) = :week " +
            "AND t.status = 'SUCCESSFUL' " +
            "AND (:institutionId IS NULL OR t.institutionId = :institutionId) " +
            "AND YEAR(t.createdAt) = :year " +
            "AND MONTH(t.createdAt) = :month")
    BigDecimal sumAmountByWeekOfMonthAndStatus(@Param("week") int week,
                                               @Param("year") int year,
                                               @Param("month") int month,
                                               @Param("institutionId")Long institutionId);

    @Query("SELECT SUM(t.transactionAmount) FROM TransactionRecord t " +
            "WHERE CEIL(DAYOFMONTH(t.createdAt) / 7) = :week " +
            "AND t.status = 'FAILED' " +
            "AND (:institutionId IS NULL OR t.institutionId = :institutionId) " +
            "AND YEAR(t.createdAt) = :year " +
            "AND MONTH(t.createdAt) = :month")
    BigDecimal sumAmountByWeekOfMonthAndFailedStatuses(@Param("week") int week,
                                                       @Param("year") int year,
                                                       @Param("month") int month,
                                                       @Param("institutionId")Long institutionId);

    @Query("SELECT COUNT(t) FROM TransactionRecord t " +
            "WHERE (:institutionId IS NULL OR t.institutionId = :institutionId) ")
    Long countTransactionsByInstitutionId(@Param("institutionId") Long institutionId);

}

