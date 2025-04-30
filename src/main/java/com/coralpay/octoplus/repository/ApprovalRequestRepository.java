package com.coralpay.octoplus.repository;

import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.coralpay.octoplus.model.ApprovalRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long> {

    ApprovalRequest findApprovalRequestById(Long id);

    @Query("SELECT a FROM ApprovalRequest a " +
            "WHERE ((:requestType IS NULL) OR (:requestType IS NOT NULL AND a.requestType = :requestType)) "+
            "AND ((:initiator IS NULL) OR (:initiator IS NOT NULL AND a.initiator like %:initiator%)) " +
            "AND ((:authorizer IS NULL) OR (:authorizer IS NOT NULL AND a.authorizer like %:authorizer%)) " +
            "AND ((:status IS NULL) OR (:status IS NOT NULL AND a.status = :status))" +
            "AND ((:institutionId IS NULL) OR (:institutionId IS NOT NULL AND a.institutionId = :institutionId))" +
            "AND ((:startDate IS NULL) OR (:startDate IS NOT NULL AND a.createdDate >= :startDate)) " +
            "AND ((:endDate IS NULL) OR (:endDate IS NOT NULL AND a.createdDate <= :endDate))")
    Page<ApprovalRequest> searchApprovalRequest(@Param("requestType") ApprovalRequestType requestType,
                                                @Param("initiator") String initiator,
                                                @Param("authorizer") String authorizer,
                                                @Param("status") ApprovalStatus status,
                                                @Param("institutionId") Long institutionId,
                                                @Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate,
                                                Pageable pageable);

    @Query("SELECT a FROM ApprovalRequest a " +
            "WHERE ((:requestType IS NULL) OR (:requestType IS NOT NULL AND a.requestType = :requestType)) "+
            "AND ((:initiator IS NULL) OR (:initiator IS NOT NULL AND a.initiator like %:initiator%)) " +
            "AND ((:authorizer IS NULL) OR (:authorizer IS NOT NULL AND a.authorizer like %:authorizer%)) " +
            "AND ((:status IS NULL) OR (:status IS NOT NULL AND a.status = :status))" +
            "AND ((:institutionId IS NULL) OR (:institutionId IS NOT NULL AND a.institutionId = :institutionId))" +
            "AND ((:startDate IS NULL) OR (:startDate IS NOT NULL AND a.createdDate >= :startDate)) " +
            "AND ((:endDate IS NULL) OR (:endDate IS NOT NULL AND a.createdDate <= :endDate))" +
            "ORDER BY a.createdDate DESC")
    List<ApprovalRequest> fetchApprovalRequest(@Param("requestType") ApprovalRequestType requestType,
                                                @Param("initiator") String initiator,
                                                @Param("authorizer") String authorizer,
                                                @Param("status") ApprovalStatus status,
                                                @Param("institutionId") Long institutionId,
                                                @Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate);
}