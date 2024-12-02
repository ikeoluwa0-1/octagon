package com.coralpay.jcard.service;

import com.coralpay.jcard.constants.PermissionsConstants;
import com.coralpay.jcard.constants.RolesConstants;
import com.coralpay.jcard.model.Permission;
import com.coralpay.jcard.model.Role;
import com.coralpay.jcard.model.User;
import com.coralpay.jcard.repository.PermissionRepository;
import com.coralpay.jcard.repository.RoleRepository;
import com.coralpay.jcard.repository.UserRepository;
import com.coralpay.jcard.util.PasswordEncryptor;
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

    public DataSeederService(RoleRepository roleRepository,
                             PermissionRepository permissionRepository,
                             UserRepository userRepository){
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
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
                PermissionsConstants.CREATE_INSTITUTION,
                PermissionsConstants.UPDATE_INSTITUTION,
                PermissionsConstants.VIEW_INSTITUTION_DETAIL,
                PermissionsConstants.VIEW_INSTITUTIONS,
                PermissionsConstants.TOGGLE_INSTITUTION_STATUS,
                PermissionsConstants.CREATE_PERMISSION,
                PermissionsConstants.VIEW_PERMISSION_DETAIL,
                PermissionsConstants.VIEW_PERMISSIONS,
                PermissionsConstants.UPDATE_PERMISSION,
                PermissionsConstants.DELETE_PERMISSION,
                PermissionsConstants.CREATE_ROLE,
                PermissionsConstants.VIEW_ROLE_DETAIL,
                PermissionsConstants.VIEW_ROLES,
                PermissionsConstants.UPDATE_ROLE,
                PermissionsConstants.DELETE_ROLE,
                PermissionsConstants.CREATE_USER,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.UPDATE_USER,
                PermissionsConstants.UNLOCK_USER,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD
        ));

        seedRoleWithPermissions(RolesConstants.ADMIN, Set.of(
                PermissionsConstants.CREATE_INSTITUTION,
                PermissionsConstants.UPDATE_INSTITUTION,
                PermissionsConstants.VIEW_INSTITUTION_DETAIL,
                PermissionsConstants.VIEW_INSTITUTIONS,
                PermissionsConstants.TOGGLE_INSTITUTION_STATUS,
                PermissionsConstants.CREATE_PERMISSION,
                PermissionsConstants.VIEW_PERMISSION_DETAIL,
                PermissionsConstants.VIEW_PERMISSIONS,
                PermissionsConstants.UPDATE_PERMISSION,
                PermissionsConstants.DELETE_PERMISSION,
                PermissionsConstants.CREATE_ROLE,
                PermissionsConstants.VIEW_ROLE_DETAIL,
                PermissionsConstants.VIEW_ROLES,
                PermissionsConstants.UPDATE_ROLE,
                PermissionsConstants.DELETE_ROLE,
                PermissionsConstants.CREATE_USER,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.UPDATE_USER,
                PermissionsConstants.UNLOCK_USER,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD
        ));

        seedRoleWithPermissions(RolesConstants.INSTITUTION_ADMIN, Set.of(
                PermissionsConstants.ACTIVATE_CARD,
                PermissionsConstants.RESET_PIN,
                PermissionsConstants.CREATE_CARD,
                PermissionsConstants.RENEW_CARD,
                PermissionsConstants.VIEW_CARDS,
                PermissionsConstants.UPDATE_CARD_STATE,
                PermissionsConstants.VIEW_ROLE_DETAIL,
                PermissionsConstants.VIEW_ROLES,
                PermissionsConstants.CREATE_USER,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.UPDATE_USER,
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
                PermissionsConstants.UPDATE_USER,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD

        ));

        seedRoleWithPermissions(RolesConstants.CORALPAY_USER, Set.of(
                PermissionsConstants.CREATE_INSTITUTION,
                PermissionsConstants.UPDATE_INSTITUTION,
                PermissionsConstants.VIEW_INSTITUTION_DETAIL,
                PermissionsConstants.VIEW_INSTITUTIONS,
                PermissionsConstants.TOGGLE_INSTITUTION_STATUS,
                PermissionsConstants.CREATE_PERMISSION,
                PermissionsConstants.VIEW_PERMISSION_DETAIL,
                PermissionsConstants.VIEW_PERMISSIONS,
                PermissionsConstants.UPDATE_PERMISSION,
                PermissionsConstants.DELETE_PERMISSION,
                PermissionsConstants.CREATE_ROLE,
                PermissionsConstants.VIEW_ROLE_DETAIL,
                PermissionsConstants.VIEW_ROLES,
                PermissionsConstants.UPDATE_ROLE,
                PermissionsConstants.DELETE_ROLE,
                PermissionsConstants.CREATE_USER,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.UPDATE_USER,
                PermissionsConstants.UNLOCK_USER,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD
        ));

        seedRoleWithPermissions(RolesConstants.ORDINARY, Set.of(
                PermissionsConstants.ACTIVATE_CARD,
                PermissionsConstants.RESET_PIN,
                PermissionsConstants.CREATE_CARD,
                PermissionsConstants.RENEW_CARD,
                PermissionsConstants.VIEW_CARDS,
                PermissionsConstants.UPDATE_CARD_STATE,
                PermissionsConstants.VIEW_INSTITUTION_DETAIL,
                PermissionsConstants.TOGGLE_USER_STATUS,
                PermissionsConstants.VIEW_USER_DETAIL,
                PermissionsConstants.VIEW_USERS,
                PermissionsConstants.UPDATE_USER,
                PermissionsConstants.ACTIVATE_USER_PASSWORD,
                PermissionsConstants.CHANGE_USER_PASSWORD,
                PermissionsConstants.FORGET_USER_PASSWORD,
                PermissionsConstants.RESEND_USER_OTP,
                PermissionsConstants.RESET_USER_PASSWORD
        ));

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
                new Permission(PermissionsConstants.CREATE_INSTITUTION),
                new Permission(PermissionsConstants.UPDATE_INSTITUTION),
                new Permission(PermissionsConstants.VIEW_INSTITUTION_DETAIL),
                new Permission(PermissionsConstants.VIEW_INSTITUTIONS),
                new Permission(PermissionsConstants.TOGGLE_INSTITUTION_STATUS),
                new Permission(PermissionsConstants.CREATE_PERMISSION),
                new Permission(PermissionsConstants.VIEW_PERMISSION_DETAIL),
                new Permission(PermissionsConstants.VIEW_PERMISSIONS),
                new Permission(PermissionsConstants.UPDATE_PERMISSION),
                new Permission(PermissionsConstants.DELETE_PERMISSION),
                new Permission(PermissionsConstants.CREATE_ROLE),
                new Permission(PermissionsConstants.VIEW_ROLE_DETAIL),
                new Permission(PermissionsConstants.VIEW_ROLES),
                new Permission(PermissionsConstants.UPDATE_ROLE),
                new Permission(PermissionsConstants.DELETE_ROLE),
                new Permission(PermissionsConstants.CREATE_USER),
                new Permission(PermissionsConstants.TOGGLE_USER_STATUS),
                new Permission(PermissionsConstants.VIEW_USER_DETAIL),
                new Permission(PermissionsConstants.VIEW_USERS),
                new Permission(PermissionsConstants.UPDATE_USER),
                new Permission(PermissionsConstants.UNLOCK_USER),
                new Permission(PermissionsConstants.ACTIVATE_USER_PASSWORD),
                new Permission(PermissionsConstants.CHANGE_USER_PASSWORD),
                new Permission(PermissionsConstants.FORGET_USER_PASSWORD),
                new Permission(PermissionsConstants.RESEND_USER_OTP),
                new Permission(PermissionsConstants.RESET_USER_PASSWORD)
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
        if (userExists != null) {
            return;        }

        // Find the SUPER_ADMIN role
        Role superAdminRole = roleRepository.findByName(RolesConstants.SUPER_ADMIN);
        if (superAdminRole == null) {
            throw new IllegalStateException("SUPER_ADMIN role must be seeded before seeding admin user.");
        }

        // Create the admin user
        User user = new User();
        user.setUsername("admin");
        user.setFirstname("admin");
        user.setLastname("admin");
        user.setPassword(PasswordEncryptor.encryptPassword("password"));
        user.setIsActive(true);
        user.setCreatedDate(LocalDateTime.now());
        user.setRoles(Set.of(superAdminRole));
        user.setPasswordChangedDate(LocalDateTime.now());

        userRepository.save(user);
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
