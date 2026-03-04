package com.investment.trinity.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.investment.trinity.service.EmailService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class ForgotPasswordController {

    @Autowired
    private EmailService emailService;

//    @Autowired
//    private AuthService authService;

//    @PostMapping("/forgot-password")
//    public ResponseEntity<String> forgotPassword(@RequestParam String email) {
//        String token = authService.generateResetToken(email);
//        if (token == null) {
//            return ResponseEntity.badRequest().body("Email not found");
//        }
//
//        String resetLink = "http://localhost:3000/reset-password?token=" + token;
//        emailService.sendEmail(email, "Password Reset Request",
//                "Click the link to reset your password: " + resetLink);
//
//        return ResponseEntity.ok("Password reset link sent to your email.");
//    }
}
