package com.coralpay.octoplus.controller;

import com.coralpay.octoplus.dto.request.LoginRequest;
import com.coralpay.octoplus.dto.request.RefreshRequest;
import com.coralpay.octoplus.dto.response.LoginResponse;
import com.coralpay.octoplus.dto.response.TokenResponse;
import com.coralpay.octoplus.service.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/authenticate")
@Api(tags = "Authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping(value = "/login")
    @ApiOperation("User Login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = authService.loginUser(loginRequest);
        return new ResponseEntity<>(loginResponse, HttpStatus.OK);
    }

    @PostMapping(value = "/token")
    @ApiOperation("Get Access Token for Integration Users")
    public ResponseEntity<?> accessToken(@RequestBody LoginRequest loginRequest) {
        TokenResponse tokenResponse = authService.accessToken(loginRequest);
        return new ResponseEntity<>(tokenResponse, HttpStatus.OK);
    }

    @PostMapping("/refresh")
    @ApiOperation("Get Refresh Token")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest request) {
        TokenResponse tokenResponse = authService.refresh(request.getRefreshToken());
        return new ResponseEntity<>(tokenResponse, HttpStatus.OK);
    }

}
