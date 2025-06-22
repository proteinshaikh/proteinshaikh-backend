package com.protein.proteinshaikh.repository;

import com.protein.proteinshaikh.model.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByEmailAndOtp(String email, String otp);
}
