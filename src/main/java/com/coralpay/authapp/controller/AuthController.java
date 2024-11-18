package com.coralpay.authapp.controller;

import com.coralpay.authapp.model.AuthData;
import com.coralpay.authapp.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/authorization")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping
    public AuthData generateToken(@RequestParam String clientId,
                                  @RequestParam String clientSecret) {
        return authService.generateAuthToken(clientId, clientSecret);
    }
}
