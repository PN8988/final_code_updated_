package com.investment.trinity.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dto.LoginRequest;
import com.dto.LoginResponse;
import com.dto.User.UserRequestDTO;
import com.dto.User.UserResponseDTO;
import com.investment.trinity.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins="http://localhost:3000")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /*
     --------------------------------------------------
     REGISTER
     POST /api/v1/auth/register
     --------------------------------------------------
    */
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(
            @Valid @RequestBody UserRequestDTO dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.register(dto));
    }

    /*
     --------------------------------------------------
     ROLE BASED LOGIN
     POST /api/v1/auth/login
     --------------------------------------------------
    */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }
}
