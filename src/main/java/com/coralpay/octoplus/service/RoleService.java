package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.RoleRequest;
import com.coralpay.octoplus.dto.response.RoleResponse;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.coralpay.octoplus.model.ApprovalRequest;
import com.coralpay.octoplus.model.Permission;
import com.coralpay.octoplus.model.Role;
import com.coralpay.octoplus.model.User;
import com.coralpay.octoplus.repository.ApprovalRequestRepository;
import com.coralpay.octoplus.repository.PermissionRepository;
import com.coralpay.octoplus.repository.RoleRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final ApprovalRequestRepository approvalRequestRepository;

    public RoleResponse initiateCreateRole(RoleRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        if (request.getName() == null || request.getName().isEmpty()) {
            return RoleResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Role name is required");
        }

        if (roleRepository.findByName(request.getName()) != null) {
            return RoleResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "Role already exists");
        }

        try {
            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.CREATE_ROLE);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return RoleResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateCreateRole", "Error while submitting create role request: " + e.getMessage());
            return RoleResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit request.");
        }
    }

    public RoleResponse createRole(RoleRequest request) {
        if (request.getName() == null || request.getName().isEmpty()) {
            return RoleResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Role name is required");
        }

        if (roleRepository.findByName(request.getName()) != null) {
            return RoleResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "Role already exists");
        }

        Role role = new Role();
        role.setName(request.getName());

        if (request.getPermissionIds() != null) {
            List<Permission> permissions = permissionRepository.findAllByIdIn(request.getPermissionIds());
            role.setPermissions(new HashSet<>(permissions));
        }

        role = roleRepository.save(role);

        return RoleResponse.fromRole(role, ResponseCode.SUCCESSFUL, "Role created successfully");
    }


    public RoleResponse getRole(Long id) {
        Role role = roleRepository.findById(id).orElse(null);

        if (role == null) {
            return RoleResponse.fromCodeAndDescription(ResponseCode.ORIGINAL_NOT_FOUND, "Role not found");
        }

        return RoleResponse.fromRole(role, ResponseCode.SUCCESSFUL, "Role retrieved successfully");
    }


    public RoleResponse getAllRoles() {
        LoggerUtility.logInfo("getAllRoles", "Fetching role list...");
        RoleResponse roleResponse = new RoleResponse();

        try{
            User user = customUserDetailsService.getLoggedInUsername();
            Set<String> userRoles = user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());

            boolean isRestrictedUser = !Collections.disjoint(userRoles, Set.of("INSTITUTION_ADMIN", "INSTITUTION_USER"));

            List<Role> roles;
            if (isRestrictedUser) {
                roles = roleRepository.findByNameIn(Set.of("MAKER", "CHECKER", "INSTITUTION_ADMIN", "INSTITUTION_USER"));
            } else {
                roles = roleRepository.findAll();
            }

            List<RoleResponse> roleResponses =  roles.stream()
                    .map(role -> RoleResponse.fromRole(role, null, null))
                    .toList();

            LoggerUtility.logInfo("getAllRoles", "Role list fetched successfully");
            roleResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            roleResponse.setResponseMessage("Successful");
            roleResponse.setRoles(roleResponses);
            return roleResponse;

        } catch (Exception e) {
            LoggerUtility.logError("getAllRoles", "Error encountered while trying to get role list: " + e);
            return RoleResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get role list");
        }
    }

    public RoleResponse initiateUpdateRole(RoleRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        if (request.getId() == null) {
            return RoleResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "id is required");
        }

        try {
            Role role = roleRepository.findById(request.getId()).orElse(null);
            if (role == null) {
                return RoleResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid id " + request.getId());
            }

            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.UPDATE_ROLE);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return RoleResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Update request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateUpdateRole", "Error while submitting update role request: " + e.getMessage());
            return RoleResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit update request.");
        }
    }

    public RoleResponse updateRole(RoleRequest request) {
        RoleResponse roleResponse;
        try {
            Role role = roleRepository.findById(request.getId()).orElse(null);

            if (role == null) {
                return RoleResponse.fromCodeAndDescription(ResponseCode.ORIGINAL_NOT_FOUND, "Role not found");
            }

            if (request.getName() != null && !request.getName().isEmpty()) {
                role.setName(request.getName());
            }

            if (request.getPermissionIds() != null) {
                List<Permission> permissions = permissionRepository.findAllByIdIn(request.getPermissionIds());
                role.setPermissions(new HashSet<>(permissions));
            }

            role = roleRepository.save(role);
            roleResponse =  RoleResponse.fromRole(role, ResponseCode.SUCCESSFUL, "Role updated successfully");
        } catch (Exception e) {
            LoggerUtility.logInfo("updateRole", "Error encountered while trying to update role: " + e.getMessage());
            e.printStackTrace();
            roleResponse = RoleResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to update role");
        }


        LoggerUtility.logInfo("updateRole", "Role Updated: " + roleResponse);
        return roleResponse;

    }

    public RoleResponse deleteRole(Long id) {
        Role role = roleRepository.findById(id).orElse(null);

        if (role == null) {
            return RoleResponse.fromCodeAndDescription(ResponseCode.ORIGINAL_NOT_FOUND, "Role not found");
        }

        roleRepository.delete(role);

        return RoleResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Role deleted successfully");
    }


}
