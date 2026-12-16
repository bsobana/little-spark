package com.earringboutique.service;

import com.earringboutique.dto.AuthResponse;
import com.earringboutique.dto.LoginRequest;
import com.earringboutique.dto.RegisterRequest;
import com.earringboutique.model.CustomerUser;
import com.earringboutique.model.Role;
import com.earringboutique.repository.CustomerUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {
    private final CustomerUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailVerificationService emailService;

    public AuthService(CustomerUserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       EmailVerificationService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String name = request.getName() == null ? "" : request.getName().trim();
        String email = request.getEmail() == null ? "" : request.getEmail().trim().toLowerCase();
        String password = request.getPassword() == null ? "" : request.getPassword();
        if (name.isEmpty() || !email.matches("^.+@.+\\..+$") || password.length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Name, a valid email and a password of at least 8 characters are required.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account already exists for this email.");
        }

        CustomerUser user = new CustomerUser();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(Role.CUSTOMER);
        user.setEnabled(false);
        user.setVerificationToken(UUID.randomUUID().toString());
        user.setVerificationExpiry(Instant.now().plusSeconds(24 * 60 * 60));
        userRepository.save(user);
        emailService.sendVerificationEmail(email, user.getVerificationToken());

        AuthResponse response = new AuthResponse();
        response.setMessage("Registration successful. Please verify your email before logging in.");
        return response;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail() == null ? "" : request.getEmail().trim().toLowerCase();
        CustomerUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Email or password is incorrect."));
        if (!passwordEncoder.matches(request.getPassword() == null ? "" : request.getPassword(),
                user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Email or password is incorrect.");
        }
        if (!user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Please verify your email before logging in.");
        }
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, jwtService.getExpirationMinutes(),
                user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    @Transactional
    public void verifyEmail(String token) {
        CustomerUser user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Verification link is invalid."));
        if (user.getVerificationExpiry() == null || user.getVerificationExpiry().isBefore(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Verification link has expired.");
        }
        user.setEnabled(true);
        user.setVerificationToken(null);
        user.setVerificationExpiry(null);
        user.markUpdated();
        userRepository.save(user);
    }

    @Transactional
    public void resendVerification(String email) {
        if (email == null) {
            return;
        }
        userRepository.findByEmail(email.trim().toLowerCase()).ifPresent(user -> {
            if (!user.isEnabled()) {
                user.setVerificationToken(UUID.randomUUID().toString());
                user.setVerificationExpiry(Instant.now().plusSeconds(24 * 60 * 60));
                user.markUpdated();
                userRepository.save(user);
                emailService.sendVerificationEmail(user.getEmail(), user.getVerificationToken());
            }
        });
    }

    @Transactional
    public void forgotPassword(String email) {
        if (email == null) {
            return;
        }
        userRepository.findByEmail(email.trim().toLowerCase()).ifPresent(user -> {
            user.setPasswordResetToken(UUID.randomUUID().toString());
            user.setPasswordResetExpiry(Instant.now().plusSeconds(60 * 60));
            user.markUpdated();
            userRepository.save(user);
            emailService.sendPasswordResetEmail(user.getEmail(), user.getPasswordResetToken());
        });
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        if (newPassword == null || newPassword.length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password must contain at least 8 characters.");
        }
        CustomerUser user = userRepository.findByPasswordResetToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Password reset link is invalid."));
        if (user.getPasswordResetExpiry() == null || user.getPasswordResetExpiry().isBefore(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password reset link has expired.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpiry(null);
        user.markUpdated();
        userRepository.save(user);
    }

    public CustomerUser getUserByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "User is not authenticated."));
    }
}
