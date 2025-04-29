package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.*;
import com.coralpay.octoplus.dto.response.*;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.coralpay.octoplus.model.ApprovalRequest;
import com.coralpay.octoplus.model.User;
import com.coralpay.octoplus.repository.ApprovalRequestRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import com.coralpay.octoplus.util.Utility;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApprovalRequestService {

    private final ApprovalRequestRepository approvalRequestRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final FinancialInstitutionService financialInstitutionService;
    private final CardProductService cardProductService;
    private final VelocityProfileService velocityProfileService;
    private final RoleService roleService;
    private final PermissionService permissionService;
    private final UserService userService;
    private final CardFeeService cardFeeService;


    public ApprovalResponseDto approveRequest(ApprovalRequestDto approvalRequestDto) {
        User user = customUserDetailsService.getLoggedInUsername();
        String authorizer = user.getFirstname() + " " + user.getLastname();

        ApprovalRequest approvalRequest = approvalRequestRepository.findById(approvalRequestDto.getRequestId()).orElse(null);
        if (approvalRequest == null) {
            return ApprovalResponseDto.fromCodeAndDescription(ResponseCode.ORIGINAL_NOT_FOUND, "Approval request not found.");
        }

        if (approvalRequest.getStatus() != ApprovalStatus.PENDING) {
            return ApprovalResponseDto.fromCodeAndDescription(ResponseCode.REQUESTED_FUNCTION_NOT_SUPPORTED, "Request is not pending approval.");
        }

        if (authorizer.equals(approvalRequest.getInitiator()) && !userService.hasRole(user, "SUPER_ADMIN")) {
                return ApprovalResponseDto.fromCodeAndDescription(
                    ResponseCode.UNAUTHORIZED, "You cannot approve a request you initiated."
            );
        }

        try {
            if (approvalRequestDto.isApproved()) {
                return processApproval(approvalRequest, authorizer);
            } else {
                updateApprovalRequest(approvalRequest, authorizer, ApprovalStatus.REJECTED, approvalRequestDto.getRejectionReason());
                return ApprovalResponseDto.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Request rejected.");
            }
        } catch (Exception e) {
            LoggerUtility.logError("approveRequest", "Error while processing approval request: " + e.getMessage());
            return ApprovalResponseDto.fromCodeAndDescription(ResponseCode.FAILED, "Failed to process approval.");
        }
    }

    private ApprovalResponseDto processApproval(ApprovalRequest approvalRequest, String authorizer) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();

        return switch (approvalRequest.getRequestType()) {
            case CREATE_INSTITUTION, UPDATE_INSTITUTION -> handleInstitutionApproval(approvalRequest, authorizer, objectMapper);
            case CREATE_ROLE, UPDATE_ROLE -> handleRoleApproval(approvalRequest, authorizer, objectMapper);
            case CREATE_PERMISSION, UPDATE_PERMISSION -> handlePermissionApproval(approvalRequest, authorizer, objectMapper);
            case CREATE_USER, UPDATE_USER -> handleUserApproval(approvalRequest, authorizer, objectMapper);
            case CREATE_CARD_PRODUCT, UPDATE_CARD_PRODUCT -> handleCardProductApproval(approvalRequest, authorizer, objectMapper);
            case CREATE_VELOCITY_PROFILE, UPDATE_VELOCITY_PROFILE -> handleVelocityProfileApproval(approvalRequest, authorizer, objectMapper);
            case CREATE_CARD_FEE, UPDATE_CARD_FEE -> handleCardFeeApproval(approvalRequest, authorizer, objectMapper);
            default ->
                    ApprovalResponseDto.fromCodeAndDescription(ResponseCode.REQUESTED_FUNCTION_NOT_SUPPORTED, "Unsupported request type.");
        };
    }

    private ApprovalResponseDto handleInstitutionApproval(ApprovalRequest approvalRequest, String authorizer, ObjectMapper objectMapper) throws IOException {
        FinancialInstitutionRequest institutionRequest = objectMapper.readValue(approvalRequest.getRequestPayload(), FinancialInstitutionRequest.class);
        FinancialInstitutionResponse response = (approvalRequest.getRequestType() == ApprovalRequestType.CREATE_INSTITUTION)
                ? financialInstitutionService.createInstitution(institutionRequest)
                : financialInstitutionService.updateInstitution(institutionRequest);

        return buildApprovalResponse(approvalRequest, authorizer, response.getResponseCode(), response.getResponseMessage());
    }

    private ApprovalResponseDto handleCardProductApproval(ApprovalRequest approvalRequest, String authorizer, ObjectMapper objectMapper) throws IOException {
        CardProductRequest cardProductRequest = objectMapper.readValue(approvalRequest.getRequestPayload(), CardProductRequest.class);
        CardProductResponse response = (approvalRequest.getRequestType() == ApprovalRequestType.CREATE_CARD_PRODUCT)
                ? cardProductService.createCardProduct(cardProductRequest)
                : cardProductService.updateCardProduct(cardProductRequest);
        return buildApprovalResponse(approvalRequest, authorizer, response.getResponseCode(), response.getResponseMessage());
    }

    private ApprovalResponseDto handleVelocityProfileApproval(ApprovalRequest approvalRequest, String authorizer, ObjectMapper objectMapper) throws IOException {
        VelocityProfileRequest velocityProfileRequest = objectMapper.readValue(approvalRequest.getRequestPayload(), VelocityProfileRequest.class);
        VelocityProfileResponse response = (approvalRequest.getRequestType() == ApprovalRequestType.CREATE_VELOCITY_PROFILE)
                ? velocityProfileService.createVelocityProfile(velocityProfileRequest)
                : velocityProfileService.updateVelocityProfile(velocityProfileRequest);
        return buildApprovalResponse(approvalRequest, authorizer, response.getResponseCode(), response.getResponseMessage());
    }

    private ApprovalResponseDto handleRoleApproval(ApprovalRequest approvalRequest, String authorizer, ObjectMapper objectMapper) throws IOException {
        RoleRequest roleRequest = objectMapper.readValue(approvalRequest.getRequestPayload(), RoleRequest.class);
        RoleResponse response = (approvalRequest.getRequestType() == ApprovalRequestType.CREATE_ROLE)
                ? roleService.createRole(roleRequest)
                : roleService.updateRole(roleRequest);

        return buildApprovalResponse(approvalRequest, authorizer, response.getResponseCode(), response.getResponseMessage());
    }

    private ApprovalResponseDto handlePermissionApproval(ApprovalRequest approvalRequest, String authorizer, ObjectMapper objectMapper) throws IOException {
        PermissionRequest permissionRequest = objectMapper.readValue(approvalRequest.getRequestPayload(), PermissionRequest.class);
        PermissionResponse response = (approvalRequest.getRequestType() == ApprovalRequestType.CREATE_PERMISSION)
                ? permissionService.createPermission(permissionRequest)
                : permissionService.updatePermission(permissionRequest);

        return buildApprovalResponse(approvalRequest, authorizer, response.getResponseCode(), response.getResponseMessage());
    }

    private ApprovalResponseDto handleCardFeeApproval(ApprovalRequest approvalRequest, String authorizer, ObjectMapper objectMapper) throws IOException {
        CardFeeRequest cardFeeRequest = objectMapper.readValue(approvalRequest.getRequestPayload(), CardFeeRequest.class);
        CardFeeResponse response = (approvalRequest.getRequestType() == ApprovalRequestType.CREATE_CARD_FEE)
                ? cardFeeService.createFee(cardFeeRequest)
                : cardFeeService.updateFee(cardFeeRequest);

        return buildApprovalResponse(approvalRequest, authorizer, response.getResponseCode(), response.getResponseMessage());
    }

    private ApprovalResponseDto handleUserApproval(ApprovalRequest approvalRequest, String authorizer, ObjectMapper objectMapper) throws IOException {
        UserRequest userRequest = objectMapper.readValue(approvalRequest.getRequestPayload(), UserRequest.class);
        UserResponse response = (approvalRequest.getRequestType() == ApprovalRequestType.CREATE_USER)
                ? userService.createUser(userRequest)
                : userService.updateUser(userRequest);

        return buildApprovalResponse(approvalRequest, authorizer, response.getResponseCode(), response.getResponseMessage());
    }

    private ApprovalResponseDto buildApprovalResponse(ApprovalRequest approvalRequest, String authorizer, String responseCode, String responseMessage) {
        if (ResponseCode.SUCCESSFUL.equals(responseCode)) {
            updateApprovalRequest(approvalRequest, authorizer, ApprovalStatus.APPROVED, null);
        }

        return ApprovalResponseDto.fromCodeAndDescription(responseCode, responseMessage);
    }

    public ApprovalResponseDto cancelRequest(CancelRequestDto cancelRequestDto) {

        ApprovalRequest approvalRequest = approvalRequestRepository.findById(cancelRequestDto.getRequestId()).orElse(null);
        if (approvalRequest == null) {
            return ApprovalResponseDto.fromCodeAndDescription(ResponseCode.ORIGINAL_NOT_FOUND, "Approval request not found.");
        }

        if (approvalRequest.getStatus() != ApprovalStatus.PENDING) {
            return ApprovalResponseDto.fromCodeAndDescription(ResponseCode.REQUESTED_FUNCTION_NOT_SUPPORTED, "Approval Request can not be cancelled.");
        }

        if (cancelRequestDto.getApprovalStatus() != ApprovalStatus.CANCELLED) {
            return ApprovalResponseDto.fromCodeAndDescription(ResponseCode.REQUESTED_FUNCTION_NOT_SUPPORTED, "Invalid approval status");
        }

        try {
            approvalRequest.setStatus(ApprovalStatus.CANCELLED);
            approvalRequest.setUpdatedDate(LocalDateTime.now());
            approvalRequestRepository.save(approvalRequest);

            return ApprovalResponseDto.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Approval Request cancelled.");

        } catch (Exception e) {
            LoggerUtility.logError("approveCreateInstitution", "Error while cancelling approval request: " + e.getMessage());
            return ApprovalResponseDto.fromCodeAndDescription(ResponseCode.FAILED, "Failed to cancel approval request.");
        }
    }

    private void updateApprovalRequest(ApprovalRequest request, String authorizer, ApprovalStatus status, String rejectionReason) {
        request.setStatus(status);
        request.setAuthorizer(authorizer);
        request.setUpdatedDate(LocalDateTime.now());
        if (status == ApprovalStatus.REJECTED) {
            request.setRejectionReason(rejectionReason);
        }
        approvalRequestRepository.save(request);
    }

    private void getResponse(ApprovalResponseDto approvalResponseDto, ApprovalRequest approvalRequest)  {
        try {
            String maskedPayload = Utility.maskPassword(approvalRequest.getRequestPayload());
            Object jsonObject = new ObjectMapper().readValue(maskedPayload, Object.class);
            approvalResponseDto.setId(approvalRequest.getId());
            approvalResponseDto.setRequestType(approvalRequest.getRequestType());
            approvalResponseDto.setRequestPayload(jsonObject);
            approvalResponseDto.setInitiator(approvalRequest.getInitiator());
            approvalResponseDto.setAuthorizer(approvalRequest.getAuthorizer());
            approvalResponseDto.setStatus(approvalRequest.getStatus());
            approvalResponseDto.setRejectionReason(approvalRequest.getRejectionReason());
            approvalResponseDto.setInstitutionId(approvalRequest.getInstitutionId());
            approvalResponseDto.setCreatedDate(approvalRequest.getCreatedDate());
            approvalResponseDto.setUpdatedDate(approvalRequest.getUpdatedDate());
        } catch (Exception e) {
            LoggerUtility.logInfo("getResponse", "Error encountered while trying to map request payload to response: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public ApprovalResponseDto findApprovalRequest(Long requestId) {
        if (requestId == null) {
            return ApprovalResponseDto.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "requestId is required");
        }
        ApprovalResponseDto approvalResponseDto = new ApprovalResponseDto();

        try {
            ApprovalRequest approvalRequest = approvalRequestRepository.findApprovalRequestById(requestId);
            getResponse(approvalResponseDto, approvalRequest);

            approvalResponseDto.setResponseCode(ResponseCode.SUCCESSFUL);
            approvalResponseDto.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("findApprovalRequest", "Error encountered while trying to get Approval Request: " + e.getMessage());
            e.printStackTrace();
            approvalResponseDto = ApprovalResponseDto.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get Approval Request");
        }

        LoggerUtility.logInfo("findApprovalRequest", "Approval Request: " + approvalResponseDto);
        return approvalResponseDto;
    }

    public Response paginatedApprovalRequest(ApprovalRequestType requestType, String initiator, String authorizer,
                                             ApprovalStatus status, Long institutionId, LocalDateTime startDate,
                                             LocalDateTime endDate, int page, int pageSize) {

        Response response = new Response();

        LoggerUtility.logInfo("paginatedApprovalRequest", "Fetching Approval Request list...");
        try {
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "id"));
            Page<ApprovalRequest> pagedResult = approvalRequestRepository.searchApprovalRequest(requestType, initiator,
                    authorizer, status, institutionId, startDate, endDate, pageable);

            LoggerUtility.logInfo("paginatedApprovalRequest", "Approval Request size is: " + pagedResult.getTotalElements());
            Page<ApprovalResponseDto> approvalResponses = pagedResult.map(this::approvalResponse);
            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Record fetched successfully");
            response.setData(approvalResponses);
        } catch (Exception ex1) {
            LoggerUtility.logError("paginatedApprovalRequest", "Exception occurred" + ex1);
        }
        return response;
    }

    public Response paginatedPendingApprovalRequest(ApprovalRequestType requestType, String initiator, String authorizer,
                                                    Long institutionId, LocalDateTime startDate,
                                                    LocalDateTime endDate, int page, int pageSize) {

        Response response = new Response();

        LoggerUtility.logInfo("paginatedApprovalRequest", "Fetching Approval Request list...");
        try {
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "id"));
            ApprovalStatus status = ApprovalStatus.PENDING;
            Page<ApprovalRequest> pagedResult = approvalRequestRepository.searchApprovalRequest(requestType, initiator,
                    authorizer, status, institutionId, startDate, endDate, pageable);

            LoggerUtility.logInfo("paginatedApprovalRequest", "Approval Request size is: " + pagedResult.getTotalElements());

            Page<ApprovalResponseDto> approvalResponses = pagedResult.map(this::approvalResponse);
            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Record fetched successfully");
            response.setData(approvalResponses);
        } catch (Exception ex1) {
            LoggerUtility.logError("paginatedApprovalRequest", "Exception occurred" + ex1);
        }
        return response;
    }

    private ApprovalResponseDto approvalResponse(ApprovalRequest ApprovalResponseDto) {
        ApprovalResponseDto response = new ApprovalResponseDto();
        getResponse(response, ApprovalResponseDto);
        return response;
    }

    public Response downloadApprovalRequest(ApprovalRequestType requestType, String initiator, String authorizer,
                                                 ApprovalStatus status, Long institutionId, LocalDateTime startDate,
                                                 LocalDateTime endDate) {

        Response response = new Response();
        try {
            // Fetch the data
            List<ApprovalRequest> approvalRequests = approvalRequestRepository.fetchApprovalRequest(
                    requestType, initiator, authorizer, status, institutionId, startDate, endDate);

            if (!approvalRequests.isEmpty()) {
                try {
                    User user = customUserDetailsService.getLoggedInUsername();
                    ApprovalRequest auditTrail = new ApprovalRequest();
                    auditTrail.setRequestType(ApprovalRequestType.DOWNLOAD_AUDIT);
                    auditTrail.setInitiator(user.getFirstname() + " " + user.getLastname());
                    auditTrail.setCreatedDate(LocalDateTime.now());
                    auditTrail.setRequestPayload("Downloaded approval requests report");
                    auditTrail.setInstitutionId(institutionId != null ? institutionId : 0L);
                    approvalRequestRepository.save(auditTrail);

                } catch (Exception ex) {
                    LoggerUtility.logError("downloadApprovalRequest", "Failed to save audit trail: " + ex.getMessage());
                }

                ByteArrayOutputStream out = new ByteArrayOutputStream();
                try (Workbook workbook = new XSSFWorkbook()) {
                    Sheet sheet = workbook.createSheet("Approval Requests");

                    // Header
                    Row headerRow = sheet.createRow(0);
                    String[] headers = {
                            "S/N", "Request Type", "Initiator", "Authorizer", "Status",
                            "Rejection Reason", "Institution ID", "Created Date", "Updated Date"
                    };
                    for (int i = 0; i < headers.length; i++) {
                        headerRow.createCell(i).setCellValue(headers[i]);
                    }

                    // Fill Data
                    int rowNum = 1;
                    int serialNumber = 1;
                    for (ApprovalRequest request : approvalRequests) {
                        Row row = sheet.createRow(rowNum++);
                        row.createCell(0).setCellValue(serialNumber++);
                        row.createCell(1).setCellValue(String.valueOf(request.getRequestType()));
                        row.createCell(2).setCellValue(request.getInitiator());
                        row.createCell(3).setCellValue(request.getAuthorizer());
                        row.createCell(4).setCellValue(String.valueOf(request.getStatus()));
                        row.createCell(5).setCellValue(request.getRejectionReason() != null ? request.getRejectionReason() : "");
                        row.createCell(6).setCellValue(request.getInstitutionId() != null ? request.getInstitutionId() : 0L);
                        row.createCell(7).setCellValue(request.getCreatedDate() != null ? request.getCreatedDate().toString() : "");
                        row.createCell(8).setCellValue(request.getUpdatedDate() != null ? request.getUpdatedDate().toString() : "");
                    }

                    // Auto-size columns
                    for (int i = 0; i < headers.length; i++) {
                        sheet.autoSizeColumn(i);
                    }

                    // Write to byte array
                    workbook.write(out);
                }

                byte[] excelBytes = out.toByteArray();
                response.setData(excelBytes);
            } else {
                response.setCode(ResponseCode.GENERAL_ERROR);
                response.setDescription("No result found");
            }
            return response;

        } catch (Exception e) {
            LoggerUtility.logError("downloadApprovalRequestExcel", "Exception occurred: " + e.getMessage());
            response.setCode(ResponseCode.FAILED);
            response.setDescription("An error occurred while fetching result");
            return response;
        }
    }
}
