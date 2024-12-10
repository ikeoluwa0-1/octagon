package com.coralpay.octoplus.service;

import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.PermissionRequest;
import com.coralpay.octoplus.dto.response.PermissionResponse;
import com.coralpay.octoplus.model.Permission;
import com.coralpay.octoplus.repository.PermissionRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;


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
