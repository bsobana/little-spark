package com.earringboutique.repository;

import com.earringboutique.model.CustomerUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerUserRepository extends JpaRepository<CustomerUser, Long> {
    Optional<CustomerUser> findByEmail(String email);
    Optional<CustomerUser> findByVerificationToken(String verificationToken);
    Optional<CustomerUser> findByPasswordResetToken(String passwordResetToken);
    boolean existsByEmail(String email);
}
