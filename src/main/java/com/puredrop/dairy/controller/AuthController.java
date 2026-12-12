
package com.puredrop.dairy.controller;

import com.puredrop.dairy.dto.LoginRequest;
import com.puredrop.dairy.dto.LoginResponse;
import com.puredrop.dairy.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {

        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }
}
