package com.earringboutique.controller;

import com.earringboutique.dto.AuthResponse;
import com.earringboutique.dto.EmailRequest;
import com.earringboutique.dto.LoginRequest;
import com.earringboutique.dto.MessageResponse;
import com.earringboutique.dto.RegisterRequest;
import com.earringboutique.dto.ResetPasswordRequest;
import com.earringboutique.dto.VerificationRequest;
import com.earringboutique.model.CustomerUser;
import com.earringboutique.service.AuthService;
import com.earringboutique.service.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public MessageResponse logout(@RequestHeader("Authorization") String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            jwtService.revoke(authorization.substring(7));
        }
        return new MessageResponse("Logged out successfully.");
    }

    @GetMapping("/me")
    public AuthResponse me(Authentication authentication) {
        CustomerUser user = authService.getUserByEmail(authentication.getName());
        return new AuthResponse(null, jwtService.getExpirationMinutes(),
                user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    @PostMapping("/verify-email")
    public MessageResponse verifyEmail(@RequestBody VerificationRequest request) {
        authService.verifyEmail(request.getToken());
        return new MessageResponse("Email verified successfully.");
    }

    @GetMapping("/verify-email")
    public MessageResponse verifyEmailByLink(@RequestParam String token) {
        authService.verifyEmail(token);
        return new MessageResponse("Email verified successfully.");
    }

    @PostMapping("/resend-verification")
    public MessageResponse resendVerification(@RequestBody EmailRequest request) {
        authService.resendVerification(request.getEmail());
        return new MessageResponse("If the account exists, a verification email has been sent.");
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@RequestBody EmailRequest request) {
        authService.forgotPassword(request.getEmail());
        return new MessageResponse("If the account exists, a password reset email has been sent.");
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.getToken(), request.getNewPassword());
        return new MessageResponse("Password reset successfully.");
    }
}
