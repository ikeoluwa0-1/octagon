package com.coralpay.octoplus.service;

import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.RoleRequest;
import com.coralpay.octoplus.dto.response.RoleResponse;
import com.coralpay.octoplus.model.Permission;
import com.coralpay.octoplus.model.Role;
import com.coralpay.octoplus.repository.PermissionRepository;
import com.coralpay.octoplus.repository.RoleRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;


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
            List<Role> roles = roleRepository.findAll();
            List<RoleResponse> roleResponses =  roles.stream()
                    .map(role -> RoleResponse.fromRole(role, null, null))
                    .toList();

            roleResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            roleResponse.setResponseMessage("Successful");
            roleResponse.setRoles(roleResponses);
            LoggerUtility.logInfo("getAllRoles", "Role list fetched successfully");
        } catch (Exception e) {
            LoggerUtility.logError("getAllRoles", "Error encountered while trying to get role list "+ e);
            roleResponse = RoleResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get role list");

        }
        LoggerUtility.logInfo("getAllRoles", "Role List: " + roleResponse);
        return roleResponse;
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
