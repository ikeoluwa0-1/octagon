package com.coralpay.octoplus.service;


import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.*;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.dto.response.UserResponse;
import com.coralpay.octoplus.model.Permission;
import com.coralpay.octoplus.model.Role;
import com.coralpay.octoplus.model.User;
import com.coralpay.octoplus.repository.RoleRepository;
import com.coralpay.octoplus.repository.UserRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import com.coralpay.octoplus.util.PasswordEncryptor;
import com.coralpay.octoplus.util.Utility;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import javax.persistence.NoResultException;
import javax.persistence.NonUniqueResultException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ModelMapper mapper;
    private final MailService mailService;


    public UserResponse createUser(UserRequest userRequest) {

        UserResponse userResponse = new UserResponse();
        try {
            // Validate mandatory fields
            if (userRequest.getUsername() == null || userRequest.getUsername().isEmpty()) {
                return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "username is required");
            }
            if (userRequest.getInstitutionId() == null || userRequest.getInstitutionId().isEmpty()) {
                return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "institutionId is required");
            }
            if (userRequest.getFirstname() == null || userRequest.getFirstname().isEmpty()) {
                return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "firstname is required");
            }
            if (userRequest.getLastname() == null || userRequest.getLastname().isEmpty()) {
                return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "lastname is required");
            }
            if (userRequest.getPassword() == null || userRequest.getPassword().isEmpty()) {
                return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "password is required");
            }
            if (userRequest.getRoles() == null || userRequest.getRoles().isEmpty()) {
                return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "At least one role is required");
            }

            // Check if user already exists
            User userExists = userRepository.findByUsername(userRequest.getUsername());
            if (userExists != null) {
                return UserResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "User already exists");
            }

            // Create user
            User user = new User();
            user.setUsername(userRequest.getUsername());
            user.setInstitutionId(userRequest.getInstitutionId());
            user.setFirstname(userRequest.getFirstname());
            user.setLastname(userRequest.getLastname());
            user.setPassword(PasswordEncryptor.encryptPassword(userRequest.getPassword()));
            user.setIsActive(true);
            user.setCreatedDate(LocalDateTime.now());

            // Assign roles and permissions
            Set<Role> roles = new HashSet<>();
            for (String roleName : userRequest.getRoles()) {
                Role role = roleRepository.findByName(roleName.toUpperCase());
                if (role == null) {
                    return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Role not found: " + roleName);
                }
                roles.add(role);
            }
            user.setRoles(roles);

            user = userRepository.save(user);
            LoggerUtility.logInfo("createUser", "User created with roles: " + roles);

            // Send email notification
            String htmlTemplate = "<html>" +
                    "<body>" +
                    "<p>Dear " + user.getFirstname() + " " + user.getLastname() + ",</p>" +
                    "<p>An account has been created for you on the Octoplus Issuing portal.</p>" +
                    "<p>Please find below the credentials to log in.</p>" +
                    "<p>Username: " + user.getUsername() + "</p>" +
                    "<p>Password: " + userRequest.getPassword() + "</p>" +
                    "<p><a href=\"https://testdev.coralpay.com:9090/octoplus-issuing-portal/#/login\">Click here to log in</a></p>" +
                    "<p>Regards</p>" +
                    "<p><br></p>" +
                    "</body>" +
                    "</html>";
            String subject = "Account Created on Account Connect";

            Response mailResponse = mailService.sendOtpEmail(user.getUsername(),
                    user.getFirstname() + " " + user.getLastname(),
                    subject, htmlTemplate);

            // Handle email response if needed
            if (!mailResponse.getCode().equals(ResponseCode.SUCCESSFUL)) {
                LoggerUtility.logInfo("createUser", "Email sending failed: " + mailResponse.getDescription());
            }

            // Build and return response
            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage("User Created Successfully");
            userResponse.setId(user.getId());
            userResponse.setUsername(user.getUsername());
            userResponse.setInstitutionId(user.getInstitutionId());
            userResponse.setLastname(user.getLastname());
            userResponse.setFirstname(user.getFirstname());
            userResponse.setIsActive(user.getIsActive());
            userResponse.setCreatedDate(user.getCreatedDate());
        } catch (Exception e) {
            LoggerUtility.logInfo("createUser", "Error encountered while trying to create user: " + e.getMessage());
            e.printStackTrace();
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to create user");

        }
        LoggerUtility.logInfo("createUser", "" + userResponse);
        return userResponse;
    }

    public UserResponse toggleUserStatus(UserStatus userStatus) {
        if (userStatus.getUsername() == null || userStatus.getUsername().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "username is required");
        }
        if (userStatus.getIsActive() == null) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "isActive is required");
        }

        UserResponse userResponse = new UserResponse();
        try {
            User userDetails = userRepository.findByUsername(userStatus.getUsername());
            boolean finduser = false;
            if (userDetails != null) {
                LoggerUtility.logInfo("User details is: {}", userDetails.toString());
                finduser = true;
            }

            if (!finduser) {
                return UserResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "User does not exist");
            }

            LoggerUtility.logInfo("updateUserStatus", "User details: " + userDetails);

            if (userDetails.getIsActive().equals(userStatus.getIsActive())) {
                String status = userStatus.getIsActive() ? "active" : "inactive";
                LoggerUtility.logInfo("updateUserStatus", "The User is already " + status);
                return UserResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "Already " + status);
            }

            userDetails.setIsActive(userStatus.getIsActive());
            userDetails.setUpdatedDate(LocalDateTime.now());
            userRepository.save(userDetails);

            LoggerUtility.logInfo("updateUserStatus", "The updated user is: " + userDetails);
            userResponse.setUsername(userDetails.getUsername());
            userResponse.setInstitutionId(userDetails.getInstitutionId());
            userResponse.setId(userDetails.getId());
            userResponse.setIsActive(userDetails.getIsActive());
            userResponse.setFirstname(userDetails.getFirstname());
            userResponse.setLastname(userDetails.getLastname());
            userResponse.setCreatedDate(userDetails.getCreatedDate());
            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage(userDetails.getUsername().toUpperCase() + " STATUS HAS BEEN UPDATED");
        } catch (Exception e) {
            LoggerUtility.logInfo("updateUserStatus", "Error encountered while trying to update user status: " + e.getMessage());
            e.printStackTrace();
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to update user status");

        }
        LoggerUtility.logInfo("updateUserStatus", "User Status Updated " + userResponse);
        return userResponse;
    }

    public UserResponse getUser(String username) {
        if (username == null || username.isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "username is required");
        }
        UserResponse userResponse = new UserResponse();

        try {
            User user = userRepository.findByUsername(username);
            if (user == null) {
                return UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid username: " + username);
            }

            // Populate basic user details
            userResponse.setUsername(user.getUsername());
            userResponse.setInstitutionId(user.getInstitutionId());
            userResponse.setId(user.getId());
            userResponse.setFirstname(user.getFirstname());
            userResponse.setLastname(user.getLastname());
            userResponse.setIsActive(user.getIsActive());
            userResponse.setCreatedDate(user.getCreatedDate());

            // Retrieve roles and permissions
            Set<Role> roles = user.getRoles();
            if (roles != null && !roles.isEmpty()) {
                // Extract role names
                List<String> roleNames = roles.stream()
                        .map(Role::getName)
                        .collect(Collectors.toList());
                userResponse.setRoles(roleNames);

                // Extract permission names
                List<String> permissions = roles.stream()
                        .flatMap(role -> role.getPermissions().stream())
                        .map(Permission::getName)
                        .distinct()
                        .collect(Collectors.toList());
                userResponse.setPermissions(permissions);
            }

            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("getUser", "Error encountered while trying to get user: " + e.getMessage());
            e.printStackTrace();
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get User");
        }

        LoggerUtility.logInfo("getUser", "User " + userResponse);
        return userResponse;
    }

    public UserResponse getUsersForInstitution(String institutionId) {
        if (institutionId == null || institutionId.isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "institutionId is required");
        }
        LoggerUtility.logInfo("getUsersForInstitution", "Fetching user list...");
        UserResponse userResponse = new UserResponse();
        try {
            boolean isActive = true;
            List<User> users = userRepository.findByInstitutionIdIgnoreCase(institutionId);
            if (users == null) {
                return UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid institutionId: " + institutionId);
            }
            List<UserResponse> userResponses = new ArrayList<>();
            for (User user : users) {
                UserResponse response = new UserResponse();
                response.setUsername(user.getUsername());
                response.setId(user.getId());
                response.setInstitutionId(user.getInstitutionId());
                response.setFirstname(user.getFirstname());
                response.setLastname(user.getLastname());
                response.setIsActive(user.getIsActive());
                response.setCreatedDate(user.getCreatedDate());
                if (user.getRoles() != null) {
                    List<String> roleNames = user.getRoles().stream()
                            .map(Role::getName)
                            .collect(Collectors.toList());
                    userResponse.setRoles(roleNames);
                }
                userResponses.add(response);
            }

            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage("Successful");
            userResponse.setUsers(userResponses);
            LoggerUtility.logInfo("getUsersForInstitution", "Institution User list fetched successfully");
        } catch (Exception e) {
            LoggerUtility.logError("getUsersForInstitution", "Error encountered while trying to get institution user list "+ e);
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get Institution User list");

        }
        LoggerUtility.logInfo("getUsersForInstitution", "Institution User List: " + userResponse);
        return userResponse;

    }


    public UserResponse findAllUsers() {
        LoggerUtility.logInfo("findAllUsers", "Fetching user list...");
        UserResponse userResponse = new UserResponse();
        try {
            List<User> users = userRepository.findAll();
            List<UserResponse> userResponses = new ArrayList<>();
            for (User user : users) {
                UserResponse response = new UserResponse();
                response.setUsername(user.getUsername());
                response.setId(user.getId());
                response.setInstitutionId(user.getInstitutionId());
                response.setFirstname(user.getFirstname());
                response.setLastname(user.getLastname());
                response.setIsActive(user.getIsActive());
                response.setCreatedDate(user.getCreatedDate());
                if (user.getRoles() != null) {
                    List<String> roleNames = user.getRoles().stream()
                            .map(Role::getName)
                            .collect(Collectors.toList());
                    userResponse.setRoles(roleNames);
                }
                userResponses.add(response);
            }

            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage("Successful");
            userResponse.setUsers(userResponses);
            LoggerUtility.logInfo("findAllUsers", "User list fetched successfully");
        } catch (Exception e) {
            LoggerUtility.logError("findAllUsers", "Error encountered while trying to get user list "+ e);
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get User list");

        }
        LoggerUtility.logInfo("findAllUsers", "User List: " + userResponse);
        return userResponse;

    }

    public UserResponse updateUser(UserRequest request) {

        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "username is required");
        }
        UserResponse userResponse = new UserResponse();
        try {
            // Fetch user details
            User userDetails = userRepository.findByUsername(request.getUsername());
            if (userDetails == null) {
                return UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid username: " + request.getUsername());
            }

            // Update user details
            if (request.getFirstname() != null && !request.getFirstname().isEmpty()) {
                userDetails.setFirstname(request.getFirstname());
            }
            if (request.getLastname() != null && !request.getLastname().isEmpty()) {
                userDetails.setLastname(request.getLastname());
            }
            userDetails.setUpdatedDate(LocalDateTime.now());

            // Update roles if provided
            if (request.getRoles() != null && !request.getRoles().isEmpty()) {
                Set<Role> roles = new HashSet<>();
                for (String roleName : request.getRoles()) {
                    Role role = roleRepository.findByName(roleName);
                    if (role == null) {
                        return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Invalid role: " + roleName);
                    }
                    roles.add(role);
                }
                userDetails.setRoles(roles);
            }

            // Save updated user
            userRepository.save(userDetails);

            LoggerUtility.logInfo("updateUser", "The updated user is: " + userDetails);

            // Prepare response
            userResponse.setUsername(userDetails.getUsername());
            userResponse.setInstitutionId(userDetails.getInstitutionId());
            userResponse.setId(userDetails.getId());
            userResponse.setLastname(userDetails.getLastname());
            userResponse.setFirstname(userDetails.getFirstname());
            userResponse.setIsActive(userDetails.getIsActive());
            userResponse.setCreatedDate(userDetails.getCreatedDate());

            // Set roles in response
            if (userDetails.getRoles() != null) {
                List<String> roleNames = userDetails.getRoles().stream()
                        .map(Role::getName)
                        .collect(Collectors.toList());
                userResponse.setRoles(roleNames);
            }

            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage("User updated successfully");
        } catch (Exception e) {
            LoggerUtility.logInfo("updateUser", "Error encountered while trying to update user: " + e.getMessage());
            e.printStackTrace();
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to update user");
        }


        LoggerUtility.logInfo("updateUser", "User Updated: " + userResponse);
        return userResponse;
    }

    public User loginUser(LoginRequest loginRequest) {
        User user = userRepository.findByUsername(loginRequest.getUsername());
        if (null == user) {
            return null;
        } else {
            user.setLoginStatus(PasswordEncryptor.checkPassword(loginRequest.getPassword(), user.getPassword()));
            return user;
        }

    }

    public void lockLogin(String username) {
        User user = userRepository.findByUsername(username);
        user.setLockedDate(LocalDateTime.now());
        userRepository.save(user);
    }

    public void updateFailedLogin(String username){
        User userExist = userRepository.findByUsername(username);
        if(userExist != null){
            userExist.setFailedLoginDate(LocalDateTime.now());

            int count = increment(userExist.getLoginAttempt());
            userExist.setLoginAttempt(count);
            userRepository.save(userExist);

        }
    }

    public static int increment(int value) {
        return value + 1;
    }

    public void updateLogin(String username){
        User userExist = userRepository.findByUsername(username);
        if(userExist != null){
            userExist.setLockedDate(null);
            userExist.setLoginAttempt(0);
            userExist.setLastLoginDate(LocalDateTime.now());
            userRepository.save(userExist);
        }
    }

    public UserResponse unlockUser(String username) {
        if (username == null || username.isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "username is required");
        }
        UserResponse userResponse = new UserResponse();
        try {
            User user = userRepository.findByUsername(username);
            if (user == null) {
                return UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid username: " + username);
            }
            user.setLockedDate(null);
            user.setLoginAttempt(0);
            userRepository.save(user);

            userResponse.setUsername(user.getUsername());
            userResponse.setInstitutionId(user.getInstitutionId());
            userResponse.setId(user.getId());
            userResponse.setFirstname(user.getFirstname());
            userResponse.setLastname(user.getLastname());
            userResponse.setIsActive(user.getIsActive());
            userResponse.setCreatedDate(user.getCreatedDate());
            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("getUser", "Error encountered while trying to get user: " + e.getMessage());
            e.printStackTrace();
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get User");

        }
        LoggerUtility.logInfo("getUser", "User " + userResponse);
        return userResponse;

    }

    public UserResponse updateUserPassword(PasswordActivationRequest request) {

        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "username is required");
        }
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "password is required");
        }
        if (request.getConfirmPassword() == null || request.getConfirmPassword().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "confirm password is required");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "password and confirm password do not match");
        }

        UserResponse userResponse = new UserResponse();
        try {
            User user = userRepository.findByUsername(request.getUsername());
            String password = PasswordEncryptor.encryptPassword(request.getPassword());
            boolean findUser = false;
            if (user != null) {
                LoggerUtility.logInfo("User details is: {}", user.toString());
                findUser = true;
            }

            if (!findUser) {
                return UserResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "User does not exist");
            }

            if (PasswordEncryptor.checkPassword(request.getPassword(), user.getPassword())) {
                LoggerUtility.logInfo("updateUserPassword", "The User new password is the same as the old password");
                return UserResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "DUPLICATE PASSWORD");
            }

            user.setPassword(password);
            user.setUpdatedDate(LocalDateTime.now());
            user.setPasswordChangedDate(LocalDateTime.now());
            userRepository.save(user);

            LoggerUtility.logInfo("updateUserPassword", "The updated user is: " + user);
            userResponse.setInstitutionId(user.getInstitutionId());
            userResponse.setIsActive(user.getIsActive());
            userResponse.setUsername(user.getUsername());
            userResponse.setCreatedDate(user.getCreatedDate());
            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage(user.getUsername().toUpperCase() + " PASSWORD HAS BEEN UPDATED");
        } catch (Exception e) {
            LoggerUtility.logInfo("updateUserPassword", "Error encountered while trying to update user password: " + e.getMessage());
            e.printStackTrace();
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to update user password");

        }
        LoggerUtility.logInfo("updateUserPassword", "User Password Updated " + userResponse);
        return userResponse;
    }

    public UserResponse changePassword(ChangePasswordDto changePasswordDto) {
        if (changePasswordDto.getUsername() == null || changePasswordDto.getUsername().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "username is required");
        }
        if (changePasswordDto.getPassword() == null || changePasswordDto.getPassword().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "new password is required");
        }
        if (changePasswordDto.getPreviousPassword() == null || changePasswordDto.getPreviousPassword().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "previous password is required");
        }
        if (changePasswordDto.getConfirmPassword() == null || changePasswordDto.getConfirmPassword().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "confirm password is required");
        }
        if (!changePasswordDto.getPassword().equals(changePasswordDto.getConfirmPassword())) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "password and confirm password do not match");
        }

        UserResponse userResponse = new UserResponse();
        try {
            User user = userRepository.findByUsername(changePasswordDto.getUsername());
            if (user == null) {
                return UserResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "User does not exist");
            }

            if (!PasswordEncryptor.checkPassword(changePasswordDto.getPreviousPassword(), user.getPassword())) {
                return UserResponse.fromCodeAndDescription(ResponseCode.UNAUTHORIZED, "previous password is incorrect");
            }

            if (PasswordEncryptor.checkPassword(changePasswordDto.getPassword(), user.getPassword())) {
                return UserResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "new password cannot be the same as the previous password");
            }

            String newPassword = PasswordEncryptor.encryptPassword(changePasswordDto.getPassword());
            user.setPassword(newPassword);
            user.setUpdatedDate(LocalDateTime.now());
            user.setPasswordChangedDate(LocalDateTime.now());
            userRepository.save(user);

            userResponse.setInstitutionId(user.getInstitutionId());
            userResponse.setIsActive(user.getIsActive());
            userResponse.setUsername(user.getUsername());
            userResponse.setCreatedDate(user.getCreatedDate());
            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage(user.getUsername().toUpperCase() + " PASSWORD HAS BEEN CHANGED");
        } catch (Exception e) {
            LoggerUtility.logInfo("changePassword", "Error encountered while trying to change user password: " + e.getMessage());
            e.printStackTrace();
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to change user password");
        }
        LoggerUtility.logInfo("changePassword", "User Password Changed " + userResponse);
        return userResponse;
    }

    public UserResponse fetchUsers(String institutionId, String username) {
        if (institutionId == null || institutionId.isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "institutionId is required");
        }
        LoggerUtility.logInfo("getUsersForInstitution", "Fetching user list...");
        UserResponse userResponse = new UserResponse();
        try {
            List<User> users;
            if (username == null || username.isEmpty()) {
                users = userRepository.findByInstitutionIdIgnoreCase(institutionId);
            } else {
                users = userRepository.findByInstitutionIdIgnoreCaseAndUsernameIgnoreCase(institutionId, username);
            }

            if (users == null) {
                return UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid institutionId: " + institutionId);
            }
            List<UserResponse> userResponses = new ArrayList<>();
            for (User user : users) {
                UserResponse response = new UserResponse();
                response.setUsername(user.getUsername());
                response.setId(user.getId());
                response.setInstitutionId(user.getInstitutionId());
                response.setFirstname(user.getFirstname());
                response.setLastname(user.getLastname());
                response.setIsActive(user.getIsActive());
                response.setCreatedDate(user.getCreatedDate());
             //   response.setRole(user.getRole());
                userResponses.add(response);
            }

            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage("Successful");
            userResponse.setUsers(userResponses);
            LoggerUtility.logInfo("getUsersForInstitution", "Institution User list fetched successfully");
        } catch (Exception e) {
            LoggerUtility.logError("getUsersForInstitution", "Error encountered while trying to get institution user list "+ e);
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get Institution User list");

        }
        LoggerUtility.logInfo("getUsersForInstitution", "Institution User List: " + userResponse);
        return userResponse;

    }

    public Response paginatedUsers(String institutionId, String username, String firstname, String lastname,  int page, int pageSize) {

        if (institutionId == null || institutionId.isEmpty()) {
            LoggerUtility.logInfo("paginatedUsers", "Bad Request. Missing key field: institutionId");
            return new Response(ResponseCode.MISSING_FIELDS, "institutionId is required");
        }

        Response response = new Response();

        LoggerUtility.logInfo("paginatedUsers", "Fetching user list...");
        try {
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "id"));
            Page<User> pagedResult = userRepository.searchUser(institutionId, username,
                    firstname, lastname, pageable);
            LoggerUtility.logInfo("paginatedUsers", "All txn size is: " + pagedResult.getSize());
            Page<UserResponse> userResponses = pagedResult.map(this::userResponse);
            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Record fetched successfully");
            response.setData(userResponses);
        } catch (NonUniqueResultException | NoResultException | DataAccessException ex) {
            LoggerUtility.logError("paginatedUsers", "Exception occurred" + ex);
        } catch (Exception ex1) {
            LoggerUtility.logError("paginatedUsers", "Exception occurred" + ex1);
        }
        return response;
    }


    private UserResponse userResponse(User user) {
        UserResponse response = new UserResponse();
        response.setUsername(user.getUsername());
        response.setId(user.getId());
        response.setInstitutionId(user.getInstitutionId());
        response.setFirstname(user.getFirstname());
        response.setLastname(user.getLastname());
        response.setIsActive(user.getIsActive());
        response.setCreatedDate(user.getCreatedDate());
      //  response.setRole(user.getRole());
        return response;
    }

    public Response forgetPassword (UserDto request) {

        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            return new Response(ResponseCode.MISSING_FIELDS, "username is required");
        }

        try {
            User user = userRepository.findByUsername(request.getUsername());
            if (user == null) {
                return new Response(ResponseCode.GENERAL_ERROR, "User does not exist");
            }

            user.setResetToken(Utility.generateOTP());
            user.setResetTokenExpirationDate(Utility.tokenExpiration());
            userRepository.save(user);

            String htmlTemplate = "<html>" +
                    "<body>" +
                    "<p>Dear " + user.getFirstname() + " " + user.getLastname() + ",</p>" +
                    "<p>Username :  " + user.getUsername() + "</p>" +
                    "<p>Account Connect Password Reset OTP :  " + user.getResetToken() + "</p>" +
                    "<p>OTP is set to expire after 5 minutes</p>" +
                    "<p>Thank you for choosing our service. We are excited to have you with us.</p>" +
                    "<p><br></p>" +
                    "</body>" +
                    "</html>";

            String subject = "One Time Password for Account Connect Portal";
            // Use MailService to send the email
            return mailService.sendOtpEmail(user.getUsername(),
                    user.getFirstname() + " " + user.getLastname(),
                    subject, htmlTemplate);

        } catch (Exception e) {
            LoggerUtility.logInfo("forgetPassword", "Error encountered while trying to reset user password: " + e.getMessage());
            e.printStackTrace();
            return new Response(ResponseCode.FAILED, "Unable to reset user password");
        }
    }

    public Response resendOTP(UserDto request) {

        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            return new Response(ResponseCode.MISSING_FIELDS, "username is required");
        }

        try {
            User user = userRepository.findByUsername(request.getUsername());
            if (user == null) {
                return new Response(ResponseCode.GENERAL_ERROR, "User does not exist");
            }

            user.setResetToken(Utility.generateOTP());
            user.setResetTokenExpirationDate(Utility.tokenExpiration());
            userRepository.save(user);

            String htmlTemplate = "<html>" +
                    "<body>" +
                    "<p>Dear " + user.getFirstname() + " " + user.getLastname() + ",</p>" +
                    "<p>Username :  " + user.getUsername() + "</p>" +
                    "<p>Account Connect Password Reset OTP :  " + user.getResetToken() + "</p>" +
                    "<p>OTP is set to expire after 5 minutes</p>" +
                    "<p>Thank you for choosing our service. We are excited to have you with us.</p>" +
                    "<p><br></p>" +
                    "</body>" +
                    "</html>";

            String subject = "One Time Password for Account Connect Portal";
            // Use MailService to send the email
            return mailService.sendOtpEmail(user.getUsername(),
                    user.getFirstname() + " " + user.getLastname(),
                    subject, htmlTemplate);

        } catch (Exception e) {
            LoggerUtility.logInfo("forgetPassword", "Error encountered while trying to reset user password: " + e.getMessage());
            e.printStackTrace();
            return new Response(ResponseCode.FAILED, "Unable to reset user password");
        }
    }


    public UserResponse resetPassword (UserOTPDto request) {

        if (request.getResetToken() == null || request.getResetToken().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Reset Token is required");
        }
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "new password is required");
        }
        if (request.getConfirmPassword() == null || request.getConfirmPassword().isEmpty()) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "confirm password is required");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return UserResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "password and confirm password do not match");
        }
        UserResponse userResponse = new UserResponse();
        try {
            User user = userRepository.findByResetToken(request.getResetToken());
            boolean findUser = false;
            if (user != null) {
                LoggerUtility.logInfo("User details is: {}", user.toString());
                findUser = true;
            }

            if (!findUser) {
                return UserResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Invalid OTP Supplied");
            }

            if (PasswordEncryptor.checkPassword(request.getPassword(), user.getPassword())) {
                LoggerUtility.logInfo("resetPassword", "The User new password is the same as the old password");
                return UserResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "DUPLICATE PASSWORD");
            }

            if (user == null) {
                return UserResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Invalid OTP supplied");
            }

            String currentDate = LocalDateTime.now().toString();
            String regDate = user.getResetTokenExpirationDate().toString();
            String result = String.valueOf(currentDate.compareTo(regDate));
            if (result.equals("1")) {
                return UserResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "OTP has expired");
            }

            String newPassword = PasswordEncryptor.encryptPassword(request.getPassword());
            user.setPassword(newPassword);
            user.setUpdatedDate(LocalDateTime.now());
            user.setIsActive(true);
            user.setPasswordChangedDate(LocalDateTime.now());
            user.setResetToken(null);
            user.setResetTokenExpirationDate(null);
            userRepository.save(user);

            userResponse.setInstitutionId(user.getInstitutionId());
            userResponse.setIsActive(user.getIsActive());
            userResponse.setUsername(user.getUsername());
            userResponse.setCreatedDate(user.getCreatedDate());
            userResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            userResponse.setResponseMessage(user.getUsername().toUpperCase() + " PASSWORD HAS BEEN CHANGED");
        } catch (Exception e) {
            LoggerUtility.logInfo("resetPassword", "Error encountered while trying to reset user password: " + e.getMessage());
            e.printStackTrace();
            userResponse = UserResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to reset user password");
        }
        LoggerUtility.logInfo("resetPassword", "User Password Changed " + userResponse);
        return userResponse;

    }


}