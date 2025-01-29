package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.PermissionRequest;
import com.coralpay.octoplus.dto.response.PermissionResponse;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.coralpay.octoplus.model.ApprovalRequest;
import com.coralpay.octoplus.model.Permission;
import com.coralpay.octoplus.model.User;
import com.coralpay.octoplus.repository.ApprovalRequestRepository;
import com.coralpay.octoplus.repository.PermissionRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final ApprovalRequestRepository approvalRequestRepository;


    public PermissionResponse initiateCreatePermission(PermissionRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        if (request.getName() == null || request.getName().isEmpty()) {
            return PermissionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Permission name is required");
        }

        if (permissionRepository.findByName(request.getName()).isPresent()) {
            return PermissionResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "Permission already exists");
        }

        try {
            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.CREATE_PERMISSION);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return PermissionResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateCreatePermission", "Error while submitting create permission request: " + e.getMessage());
            return PermissionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit request.");
        }
    }

    // Create a new permission
    public PermissionResponse createPermission(PermissionRequest request) {
        if (permissionRepository.findByName(request.getName()).isPresent()) {
            return PermissionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Permission already exists");
        }

        Permission permission = new Permission();
        permission.setName(request.getName());
        Permission savedPermission = permissionRepository.save(permission);

        return PermissionResponse.fromEntity(savedPermission, ResponseCode.SUCCESSFUL, "Permission created successfully");
    }

    // Get a permission by ID
    public PermissionResponse getPermission(Long id) {
        Permission permission = permissionRepository.findById(id).orElse(null);

        if (permission == null) {
            return PermissionResponse.fromCodeAndDescription(ResponseCode.ORIGINAL_NOT_FOUND, "permission not found");
        }

        return PermissionResponse.fromEntity(permission, ResponseCode.SUCCESSFUL,"Permission retrieved successfully");
    }

    // List all permissions
    public PermissionResponse getAllPermissions() {
        LoggerUtility.logInfo("getAllPermissions", "Fetching permission list...");
        PermissionResponse permissionResponse = new PermissionResponse();

        try{
            List<Permission> permissions = permissionRepository.findAll();
            List<PermissionResponse> permissionResponses =  permissions.stream()
                    .map(permission -> PermissionResponse.fromEntity(permission, null, null))
                    .toList();

            permissionResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            permissionResponse.setResponseMessage("Successful");
            permissionResponse.setPermissions(permissionResponses);
            LoggerUtility.logInfo("getAllPermissions", "Permission list fetched successfully");
        } catch (Exception e) {
            LoggerUtility.logError("getAllPermissions", "Error encountered while trying to get permission list "+ e);
            permissionResponse = PermissionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get permission list");

        }
        LoggerUtility.logInfo("getAllPermissions", "Permission List: " + permissionResponse);
        return permissionResponse;
    }

    public PermissionResponse initiateUpdatePermission(PermissionRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        if (request.getId() == null) {
            return PermissionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "id is required");
        }

        try {
            Permission permission = permissionRepository.findById(request.getId()).orElse(null);
            if (permission == null) {
                return PermissionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid id " + request.getId());
            }

            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.UPDATE_PERMISSION);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return PermissionResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Update request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateUpdatePermission", "Error while submitting update permission request: " + e.getMessage());
            return PermissionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit update request.");
        }
    }

    // Update a permission
    public PermissionResponse updatePermission(PermissionRequest request) {

        PermissionResponse permissionResponse;
        try {
            Permission permission = permissionRepository.findById(request.getId()).orElse(null);

            if (permission == null) {
                return PermissionResponse.fromCodeAndDescription(ResponseCode.ORIGINAL_NOT_FOUND, "Permission not found");
            }

            if (request.getName() != null && !request.getName().isEmpty()) {
                permission.setName(request.getName());
            } else {
                return PermissionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Name is required");
            }

            permission = permissionRepository.save(permission);
            permissionResponse =  PermissionResponse.fromEntity(permission, ResponseCode.SUCCESSFUL, "Permission updated successfully");
        } catch (Exception e) {
            LoggerUtility.logInfo("updatePermission", "Error encountered while trying to update Permission: " + e.getMessage());
            e.printStackTrace();
            permissionResponse = PermissionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to update Permission");
        }


        LoggerUtility.logInfo("updatePermission", "Permission Updated: " + permissionResponse);
        return permissionResponse;
    }

    // Delete a permission
    public PermissionResponse deletePermission(Long id) {
        Permission permission = permissionRepository.findById(id).orElse(null);
        if (permission == null) {
            return PermissionResponse.fromCodeAndDescription(ResponseCode.ORIGINAL_NOT_FOUND, "Permission not found");
        }

        permissionRepository.delete(permission);
        return PermissionResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Permission deleted successfully");
    }

}
