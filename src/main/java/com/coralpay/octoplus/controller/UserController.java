package com.coralpay.octoplus.controller;

import com.coralpay.octoplus.dto.request.*;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.dto.response.UserResponse;
import com.coralpay.octoplus.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user")
@Api(tags = "User")
public class UserController {


    private final UserService userService;

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CORALPAY_USER', 'INSTITUTION_ADMIN')")
    @PostMapping(value = "/initiatecreateuser")
    @ApiOperation("Initiate Create User")
    public ResponseEntity<UserResponse> initiateCreateUser(@RequestBody UserRequest request) {
        UserResponse response = userService.initiateCreateUser(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('MAKER')")
    @PostMapping(value = "/initiateupdateuser")
    @ApiOperation("Initiate Update User")
    public ResponseEntity<UserResponse> initiateUpdateUser(@RequestBody UserRequest request) {
        UserResponse response = userService.initiateUpdateUser(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'CORALPAY_USER', 'API_USER')")
    @PutMapping(value = "/togglestatus")
    @ApiOperation("Toggle User Status")
    public ResponseEntity<UserResponse> toggleUserStatus(@Validated @RequestBody UserStatus userStatus) {
        UserResponse user = userService.toggleUserStatus(userStatus);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'INSTITUTION_USER', 'CORALPAY_USER', 'API_USER')")
    @GetMapping
    @ApiOperation("Get User by username")
    public ResponseEntity<UserResponse> getUser(@RequestParam String username) {
        UserResponse user = userService.getUser(username);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'INSTITUTION_USER', 'CORALPAY_USER', 'API_USER')")
    @GetMapping(value = "/list")
    @ApiOperation("Fetch Users for institution")
    public ResponseEntity<?> listUsers(@RequestParam(required = false) Long institutionId,
                                             @RequestParam(required = false) String username,
                                             @RequestParam(required = false) String firstname,
                                             @RequestParam(required = false) String lastname,
                                             @RequestParam(defaultValue = "0") Integer page,
                                             @RequestParam(defaultValue = "10") Integer pageSize) {
        Response response = new Response();
        response = userService.paginatedUsers(institutionId, username, firstname, lastname, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'INSTITUTION_ADMIN', 'CORALPAY_USER', 'API_USER')")
    @PutMapping("/unlock")
    public ResponseEntity<UserResponse> unlockUser(@Validated @RequestBody UserDto request){
        UserResponse user = userService.unlockUser(request.getUsername());
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PutMapping(value = "/passwordactivation")
    @ApiOperation("Activate User password")
    public ResponseEntity<UserResponse> passwordActivation(@Validated @RequestBody PasswordActivationRequest passwordActivationRequest) {
        UserResponse user = userService.updateUserPassword(passwordActivationRequest);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'INSTITUTION_USER', 'CORALPAY_USER', 'API_USER')")
    @PutMapping("/changepassword")
    @ApiOperation("Change  User password")
    public ResponseEntity<UserResponse> changePassword(@Validated @RequestBody ChangePasswordDto request){
        UserResponse user = userService.changePassword(request);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PutMapping("/forgetpassword")
    @ApiOperation("Forgot User password")
    public ResponseEntity<?> forgetPassword(@Validated @RequestBody UserDto request){
        Response response = userService.forgetPassword(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/resendotp")
    @ApiOperation("Resend OTP")
    public ResponseEntity<?> resendOTP(@Validated @RequestBody UserDto request){
        Response response = userService.resendOTP(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/resetPassword")
    @ApiOperation("Reset Password")
    public ResponseEntity<?> resetPassword(@Validated @RequestBody UserOTPDto request){
        UserResponse response = userService.resetPassword(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }



}
