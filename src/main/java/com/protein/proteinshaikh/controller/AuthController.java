package com.protein.proteinshaikh.controller;

import com.protein.proteinshaikh.dto.*;
import com.protein.proteinshaikh.service.AuthService;
import com.protein.proteinshaikh.util.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService auth;
    private final JwtTokenProvider jwt;

    @GetMapping("/")
    public String index() { return "ProteinShaikh-backend Spring API is running"; }

    @PostMapping("/register")
    public void register(@RequestBody @Valid RegisterRequest r) {
        auth.register(r);
        log.info("📨  Register request for {}", r.email());
    }

    @PostMapping("/verify-email")
    public void verify(@RequestBody @Valid OtpRequest r) {
        auth.verifyOtp(r);
        log.info("✅  Email verified for {} with OTP {}", r.email(), r.otp());
    }

    @PostMapping("/login")
    public JwtResponse login(@RequestBody @Valid LoginRequest r) {
        String token = auth.login(r);
        log.info("🔑  Issued JWT for {} → {}", r.email(), token);
        return new JwtResponse(token, r.email());
    }

    @PostMapping("/forgot-password")
    public void forgot(@RequestBody @Valid ForgotPasswordRequest r) {
        auth.forgot(r);
        log.info("🔐  Forgot‑password OTP sent to {}", r.email());
    }

    @PostMapping("/reset-password")
    public void reset(@RequestBody @Valid ResetPasswordRequest r) {
        auth.reset(r);
        log.info("🔄  Password reset for {} (OTP {})", r.email(), r.otp());
    }

    @PostMapping("/refresh-token")
    public JwtResponse refresh(@AuthenticationPrincipal UserDetails ud) {
        String token = jwt.generate(ud.getUsername());
        log.info("♻️   Refreshed JWT for {} → {}", ud.getUsername(), token);
        return new JwtResponse(token, ud.getUsername());
    }
}
