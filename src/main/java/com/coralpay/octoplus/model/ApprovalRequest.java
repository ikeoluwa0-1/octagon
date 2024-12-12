package com.coralpay.octoplus.model;


import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
@Entity
@Table
public class ApprovalRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private ApprovalRequestType requestType;
    private String requestPayload;
    private String initiator;
    private String authorizer;
    @Enumerated(EnumType.STRING)
    private ApprovalStatus status;
    private String rejectionReason;
    private Long institutionId;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

}
