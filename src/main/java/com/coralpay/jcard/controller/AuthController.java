package com.coralpay.jcard.controller;

import com.coralpay.jcard.model.AuthData;
import com.coralpay.jcard.service.AuthService;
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
