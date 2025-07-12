package com.coralpay.octoplus.service;

import com.coralpay.octoplus.constants.PermissionsConstants;
import com.coralpay.octoplus.constants.RolesConstants;
import com.coralpay.octoplus.model.FinancialInstitution;
import com.coralpay.octoplus.model.Permission;
import com.coralpay.octoplus.model.Role;
import com.coralpay.octoplus.model.User;
import com.coralpay.octoplus.repository.FinancialInstitutionRepository;
import com.coralpay.octoplus.repository.PermissionRepository;
import com.coralpay.octoplus.repository.RoleRepository;
import com.coralpay.octoplus.repository.UserRepository;
import com.coralpay.octoplus.util.PasswordEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DataSeederService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final FinancialInstitutionRepository financialInstitutionRepository;

    public DataSeederService(RoleRepository roleRepository,
                             PermissionRepository permissionRepository,
                             UserRepository userRepository,
                             FinancialInstitutionRepository financialInstitutionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.financialInstitutionRepository = financialInstitutionRepository;
    }

    @Transactional
    public void seedData() {
        // Seed permissions
        Set<Permission> permissions = createPermissions();
        seedPermissions(permissions);

        // Seed roles with associated permissions
        seedRoleWithPermissions(RolesConstants.SUPER_ADMIN, Set.of(
                PermissionsConstants.ACTIVATE_CARD,
                PermissionsConstants.RESET_PIN,
                PermissionsConstants.CREATE_CARD,
                PermissionsConstants.RENEW_CARD,
                PermissionsConstants.VIEW_CARDS,
                PermissionsConstants.UPDATE_CARD_STATE,
                PermissionsConstants.UPLOAD_CARD_FILE,
                PermissionsConstants.VIEW_CARD_FILES,
                PermissionsConstants.DOWNLOAD_CARD_FILES,
                PermissionsConstants.VIEW_INSTITUTION_DETAIL,
                PermissionsConstants.VIEW_INSTITUTIONS,
                PermissionsConstants.TOGGLE_INSTITUTION_STATUS,
                PermissionsConstants.VIEW_PERMISSION_DETAIL,
                PermissionsConstants.VIEW_PERMISSIONS,
                PermissionsConstants.DELETE_PERMISSION,
                PermissionsConstants.VIEW_ROLE_DETAIL,
                PermissionsConstants.VIEW_ROLES,
                PermissionsConstants.DELETE_ROLE,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.UNLOCK_USER,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD,
                PermissionsConstants.VIEW_CARD_PRODUCT_DETAIL,
                PermissionsConstants.VIEW_CARD_PRODUCTS,
                PermissionsConstants.VIEW_VELOCITY_PROFILE_DETAIL,
                PermissionsConstants.VIEW_VELOCITY_PROFILES,
                PermissionsConstants.VIEW_CARD_FEE_DETAIL,
                PermissionsConstants.VIEW_CARD_FEES,
                PermissionsConstants.UPDATE_CARD_PRODUCT_FEE,
                PermissionsConstants.UPDATE_CARD_PRODUCT_VELOCITY_PROFILE
        ));

        seedRoleWithPermissions(RolesConstants.CORALPAY_ADMIN, Set.of(
                PermissionsConstants.VIEW_INSTITUTION_DETAIL,
                PermissionsConstants.VIEW_INSTITUTIONS,
                PermissionsConstants.TOGGLE_INSTITUTION_STATUS,
                PermissionsConstants.VIEW_PERMISSION_DETAIL,
                PermissionsConstants.VIEW_PERMISSIONS,
                PermissionsConstants.DELETE_PERMISSION,
                PermissionsConstants.VIEW_ROLE_DETAIL,
                PermissionsConstants.VIEW_ROLES,
                PermissionsConstants.DELETE_ROLE,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.UNLOCK_USER,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD,
                PermissionsConstants.VIEW_CARD_PRODUCT_DETAIL,
                PermissionsConstants.VIEW_CARD_PRODUCTS,
                PermissionsConstants.VIEW_VELOCITY_PROFILE_DETAIL,
                PermissionsConstants.VIEW_VELOCITY_PROFILES,
                PermissionsConstants.VIEW_CARD_FEE_DETAIL,
                PermissionsConstants.VIEW_CARD_FEES,
                PermissionsConstants.UPDATE_CARD_PRODUCT_FEE,
                PermissionsConstants.UPDATE_CARD_PRODUCT_VELOCITY_PROFILE
        ));

        seedRoleWithPermissions(RolesConstants.INSTITUTION_ADMIN, Set.of(
                PermissionsConstants.ACTIVATE_CARD,
                PermissionsConstants.RESET_PIN,
                PermissionsConstants.CREATE_CARD,
                PermissionsConstants.RENEW_CARD,
                PermissionsConstants.VIEW_CARDS,
                PermissionsConstants.UPDATE_CARD_STATE,
                PermissionsConstants.UPLOAD_CARD_FILE,
                PermissionsConstants.VIEW_CARD_FILES,
                PermissionsConstants.DOWNLOAD_CARD_FILES,
                PermissionsConstants.VIEW_ROLE_DETAIL,
                PermissionsConstants.VIEW_ROLES,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.UNLOCK_USER,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD,
                PermissionsConstants.VIEW_INSTITUTION_DETAIL
        ));

        seedRoleWithPermissions(RolesConstants.CUSTOMER_SUPPORT, Set.of(
                PermissionsConstants.VIEW_CARDS,
                PermissionsConstants.VIEW_INSTITUTION_DETAIL,
                PermissionsConstants.VIEW_INSTITUTIONS,
                PermissionsConstants.VIEW_PERMISSION_DETAIL,
                PermissionsConstants.VIEW_PERMISSIONS,
                PermissionsConstants.VIEW_ROLE_DETAIL,
                PermissionsConstants.VIEW_ROLES,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD,
                PermissionsConstants.VIEW_CARD_PRODUCT_DETAIL,
                PermissionsConstants.VIEW_CARD_PRODUCTS,
                PermissionsConstants.VIEW_VELOCITY_PROFILE_DETAIL,
                PermissionsConstants.VIEW_VELOCITY_PROFILES,
                PermissionsConstants.VIEW_CARD_FEE_DETAIL,
                PermissionsConstants.VIEW_CARD_FEES,
                PermissionsConstants.UPDATE_CARD_PRODUCT_FEE,
                PermissionsConstants.UPDATE_CARD_PRODUCT_VELOCITY_PROFILE
        ));

        seedRoleWithPermissions(RolesConstants.CORALPAY_USER, Set.of(
                PermissionsConstants.VIEW_INSTITUTION_DETAIL,
                PermissionsConstants.VIEW_INSTITUTIONS,
                PermissionsConstants.TOGGLE_INSTITUTION_STATUS,
                PermissionsConstants.VIEW_PERMISSION_DETAIL,
                PermissionsConstants.VIEW_PERMISSIONS,
                PermissionsConstants.VIEW_ROLE_DETAIL,
                PermissionsConstants.VIEW_ROLES,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.UNLOCK_USER,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD,
                PermissionsConstants.VIEW_CARD_PRODUCT_DETAIL,
                PermissionsConstants.VIEW_CARD_PRODUCTS,
                PermissionsConstants.VIEW_VELOCITY_PROFILE_DETAIL,
                PermissionsConstants.VIEW_VELOCITY_PROFILES,
                PermissionsConstants.VIEW_CARD_FEE_DETAIL,
                PermissionsConstants.VIEW_CARD_FEES,
                PermissionsConstants.UPDATE_CARD_PRODUCT_FEE,
                PermissionsConstants.UPDATE_CARD_PRODUCT_VELOCITY_PROFILE
        ));

        seedRoleWithPermissions(RolesConstants.INSTITUTION_USER, Set.of(
                PermissionsConstants.ACTIVATE_CARD,
                PermissionsConstants.RESET_PIN,
                PermissionsConstants.CREATE_CARD,
                PermissionsConstants.RENEW_CARD,
                PermissionsConstants.VIEW_CARDS,
                PermissionsConstants.UPDATE_CARD_STATE,
                PermissionsConstants.UPLOAD_CARD_FILE,
                PermissionsConstants.VIEW_CARD_FILES,
                PermissionsConstants.DOWNLOAD_CARD_FILES,
                PermissionsConstants.VIEW_INSTITUTION_DETAIL,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD
        ));

        seedRoleWithPermissions(RolesConstants.MAKER, Set.of(
                PermissionsConstants.INITIATE_CREATE_INSTITUTION,
                PermissionsConstants.INITIATE_UPDATE_INSTITUTION,
                PermissionsConstants.INITIATE_CREATE_PERMISSION,
                PermissionsConstants.INITIATE_UPDATE_PERMISSION,
                PermissionsConstants.INITIATE_CREATE_ROLE,
                PermissionsConstants.INITIATE_UPDATE_ROLE,
                PermissionsConstants.INITIATE_CREATE_USER,
                PermissionsConstants.INITIATE_UPDATE_USER,
                PermissionsConstants.INITIATE_CREATE_CARD_PRODUCT,
                PermissionsConstants.INITIATE_UPDATE_CARD_PRODUCT,
                PermissionsConstants.INITIATE_CREATE_VELOCITY_PROFILE,
                PermissionsConstants.INITIATE_UPDATE_VELOCITY_PROFILE,
                PermissionsConstants.INITIATE_CREATE_CARD_FEE,
                PermissionsConstants.INITIATE_UPDATE_CARD_FEE,
                PermissionsConstants.CANCEL_REQUEST,
                PermissionsConstants.VIEW_REQUEST_DETAIL,
                PermissionsConstants.VIEW_REQUESTS
        ));

        seedRoleWithPermissions(RolesConstants.CHECKER, Set.of(
                PermissionsConstants.APPROVE_REQUEST,
                PermissionsConstants.VIEW_REQUEST_DETAIL,
                PermissionsConstants.VIEW_REQUESTS
        ));

        seedRoleWithPermissions(RolesConstants.API_USER, Set.of(
                PermissionsConstants.ACTIVATE_CARD,
                PermissionsConstants.RESET_PIN,
                PermissionsConstants.CREATE_CARD,
                PermissionsConstants.RENEW_CARD,
                PermissionsConstants.VIEW_CARDS,
                PermissionsConstants.UPDATE_CARD_STATE,
                PermissionsConstants.UPLOAD_CARD_FILE,
                PermissionsConstants.VIEW_CARD_FILES,
                PermissionsConstants.DOWNLOAD_CARD_FILES,
                PermissionsConstants.VIEW_ROLE_DETAIL,
                PermissionsConstants.VIEW_ROLES,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.UNLOCK_USER,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD,
                PermissionsConstants.VIEW_INSTITUTION_DETAIL
        ));

        // Seed Coralpay Institution
        seedCoralpayInstitution();

        // Seed admin user
        seedAdminUser();
    }

    private Set<Permission> createPermissions() {
        return Set.of(
                new Permission(PermissionsConstants.ACTIVATE_CARD),
                new Permission(PermissionsConstants.RESET_PIN),
                new Permission(PermissionsConstants.CREATE_CARD),
                new Permission(PermissionsConstants.RENEW_CARD),
                new Permission(PermissionsConstants.VIEW_CARDS),
                new Permission(PermissionsConstants.UPDATE_CARD_STATE),
                new Permission(PermissionsConstants.UPLOAD_CARD_FILE),
                new Permission(PermissionsConstants.VIEW_CARD_FILES),
                new Permission(PermissionsConstants.DOWNLOAD_CARD_FILES),
                new Permission(PermissionsConstants.INITIATE_CREATE_INSTITUTION),
                new Permission(PermissionsConstants.INITIATE_UPDATE_INSTITUTION),
                new Permission(PermissionsConstants.VIEW_INSTITUTION_DETAIL),
                new Permission(PermissionsConstants.VIEW_INSTITUTIONS),
                new Permission(PermissionsConstants.TOGGLE_INSTITUTION_STATUS),
                new Permission(PermissionsConstants.INITIATE_CREATE_PERMISSION),
                new Permission(PermissionsConstants.INITIATE_UPDATE_PERMISSION),
                new Permission(PermissionsConstants.VIEW_PERMISSION_DETAIL),
                new Permission(PermissionsConstants.VIEW_PERMISSIONS),
                new Permission(PermissionsConstants.DELETE_PERMISSION),
                new Permission(PermissionsConstants.INITIATE_CREATE_ROLE),
                new Permission(PermissionsConstants.INITIATE_UPDATE_ROLE),
                new Permission(PermissionsConstants.VIEW_ROLE_DETAIL),
                new Permission(PermissionsConstants.VIEW_ROLES),
                new Permission(PermissionsConstants.DELETE_ROLE),
                new Permission(PermissionsConstants.INITIATE_CREATE_USER),
                new Permission(PermissionsConstants.INITIATE_UPDATE_USER),
                new Permission(PermissionsConstants.TOGGLE_USER_STATUS),
                new Permission(PermissionsConstants.VIEW_USER_DETAIL),
                new Permission(PermissionsConstants.VIEW_USERS),
                new Permission(PermissionsConstants.UNLOCK_USER),
                new Permission(PermissionsConstants.ACTIVATE_USER_PASSWORD),
                new Permission(PermissionsConstants.CHANGE_USER_PASSWORD),
                new Permission(PermissionsConstants.FORGET_USER_PASSWORD),
                new Permission(PermissionsConstants.RESEND_USER_OTP),
                new Permission(PermissionsConstants.RESET_USER_PASSWORD),
                new Permission(PermissionsConstants.APPROVE_REQUEST),
                new Permission(PermissionsConstants.CANCEL_REQUEST),
                new Permission(PermissionsConstants.VIEW_REQUEST_DETAIL),
                new Permission(PermissionsConstants.VIEW_REQUESTS),
                new Permission(PermissionsConstants.INITIATE_CREATE_CARD_PRODUCT),
                new Permission(PermissionsConstants.INITIATE_UPDATE_CARD_PRODUCT),
                new Permission(PermissionsConstants.VIEW_CARD_PRODUCT_DETAIL),
                new Permission(PermissionsConstants.VIEW_CARD_PRODUCTS),
                new Permission(PermissionsConstants.UPDATE_CARD_PRODUCT_FEE),
                new Permission(PermissionsConstants.UPDATE_CARD_PRODUCT_VELOCITY_PROFILE),
                new Permission(PermissionsConstants.INITIATE_CREATE_VELOCITY_PROFILE),
                new Permission(PermissionsConstants.INITIATE_UPDATE_VELOCITY_PROFILE),
                new Permission(PermissionsConstants.VIEW_VELOCITY_PROFILE_DETAIL),
                new Permission(PermissionsConstants.VIEW_VELOCITY_PROFILES),
                new Permission(PermissionsConstants.INITIATE_CREATE_CARD_FEE),
                new Permission(PermissionsConstants.INITIATE_UPDATE_CARD_FEE),
                new Permission(PermissionsConstants.VIEW_CARD_FEE_DETAIL),
                new Permission(PermissionsConstants.VIEW_CARD_FEES)
                );
    }

    private void seedRoleWithPermissions(String roleName, Set<String> permissionNames) {
        // Check if the role already exists
        Role role = roleRepository.findByName(roleName);
        if (role == null) {
            role = new Role();
            role.setName(roleName);
        }

        // Fetch permissions in a single query
        List<Permission> existingPermissions = permissionRepository.findByNameIn(permissionNames);
        Set<Permission> permissions = new HashSet<>(existingPermissions);

        role.setPermissions(permissions);

        // Save the role
        roleRepository.save(role);
    }

    private void seedAdminUser() {
        // Check if the admin user already exists
        User userExists = userRepository.findByUsername("admin");
        Role makerRole = roleRepository.findByName(RolesConstants.MAKER);
        Role checkerRole = roleRepository.findByName(RolesConstants.CHECKER);
        if (userExists != null) {
            return;        }

        // Find the SUPER_ADMIN role
        Role superAdminRole = roleRepository.findByName(RolesConstants.SUPER_ADMIN);
        if (superAdminRole == null) {
            throw new IllegalStateException("SUPER_ADMIN role must be seeded before seeding admin user.");
        }

        FinancialInstitution institution = financialInstitutionRepository.findByBin("00000000").orElse(null);
        if (institution == null) {
            throw new IllegalStateException("Coralpay Institution must be seeded before seeding super admin user.");
        }


        // Create the admin user
        User user = new User();
        user.setUsername("admin");
        user.setFirstname("admin");
        user.setLastname("admin");
        user.setInstitutionId(institution.getId());
        user.setPassword(PasswordEncryptor.encryptPassword("password"));
        user.setIsActive(true);
        user.setCreatedDate(LocalDateTime.now());
        user.setRoles(Set.of(superAdminRole, makerRole, checkerRole));
        user.setPasswordChangedDate(LocalDateTime.now());

        userRepository.save(user);
    }

    private void seedCoralpayInstitution() {
        FinancialInstitution institutionExists = financialInstitutionRepository.findByBin("00000000").orElse(null);
        if (institutionExists != null) {  return; }

        FinancialInstitution financialInstitution = new FinancialInstitution();
        financialInstitution.setBin("00000000");
        financialInstitution.setInstitutionCode("INST/CP");
        financialInstitution.setName("CORALPAY");
        financialInstitution.setCountry("NIGERIA");
        financialInstitution.setIsActive(true);
        financialInstitutionRepository.save(financialInstitution);
    }

    private void seedPermissions(Set<Permission> permissions) {
        // Extract permission names from the set
        Set<String> permissionNames = permissions.stream()
                .map(Permission::getName)
                .collect(Collectors.toSet());

        // Find existing permissions in the database
        List<Permission> existingPermissions = permissionRepository.findByNameIn(permissionNames);

        // Filter out permissions that already exist
        Set<String> existingPermissionNames = existingPermissions.stream()
                .map(Permission::getName)
                .collect(Collectors.toSet());

        Set<Permission> newPermissions = permissions.stream()
                .filter(permission -> !existingPermissionNames.contains(permission.getName()))
                .collect(Collectors.toSet());

        // Save only new permissions
        if (!newPermissions.isEmpty()) {
            permissionRepository.saveAll(newPermissions);
        }
    }
}
