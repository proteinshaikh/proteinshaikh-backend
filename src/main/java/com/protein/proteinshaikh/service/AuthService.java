package com.protein.proteinshaikh.service;

import com.protein.proteinshaikh.dto.*;
import com.protein.proteinshaikh.model.User;
import com.protein.proteinshaikh.model.VerificationToken;
import com.protein.proteinshaikh.repository.UserRepository;
import com.protein.proteinshaikh.repository.VerificationTokenRepository;
import com.protein.proteinshaikh.util.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final VerificationTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final EmailService email;
    private final JwtTokenProvider jwt;

    /**
     * --- public API matching your endpoints ---
     */

    public void register(RegisterRequest r) {
        if (users.existsByEmail(r.email())) throw new IllegalStateException("Email exists");
        var u = new User();
        u.setEmail(r.email());
        u.setPassword(encoder.encode(r.password()));
        u.setName(r.name());
        users.save(u);
        sendOtp(r.email());
    }

    public void verifyOtp(OtpRequest r) {
        var vt = tokens.findByEmailAndOtp(r.email(), r.otp())
                .orElseThrow(() -> new IllegalStateException("Invalid OTP"));
        if (vt.getExpiresAt().isBefore(Instant.now())) throw new IllegalStateException("Expired");
        var u = users.findByEmail(r.email()).orElseThrow();
        u.setEnabled(true);
        users.save(u);
        tokens.delete(vt);
    }

    public String login(LoginRequest r) {
        var u = users.findByEmail(r.email()).orElseThrow();
        if (!u.isEnabled()) throw new IllegalStateException("Verify e‑mail first");
        if (!encoder.matches(r.password(), u.getPassword())) throw new IllegalStateException("Bad creds");
        return jwt.generate(u.getEmail());
    }

    public void forgot(ForgotPasswordRequest r) {
        sendOtp(r.email());
    }

    public void reset(ResetPasswordRequest r) {
        verifyOtp(new OtpRequest(r.email(), r.otp()));
        var u = users.findByEmail(r.email()).orElseThrow();
        u.setPassword(encoder.encode(r.password()));
        users.save(u);
    }

    /**
     * --- helpers ---
     */

    private void sendOtp(String emailAddr) {
        String otp = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        tokens.save(new VerificationToken(null, emailAddr, otp,
                Instant.now().plus(10, ChronoUnit.MINUTES)));
        email.sendOtp(emailAddr, otp);
    }
}
