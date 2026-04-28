package com.careerpath.backend.service;

import com.careerpath.backend.dto.*;
import com.careerpath.backend.entity.OtpToken;
import com.careerpath.backend.entity.Role;
import com.careerpath.backend.entity.Status;
import com.careerpath.backend.entity.User;
import com.careerpath.backend.repository.OtpTokenRepository;
import com.careerpath.backend.repository.UserRepository;
import com.careerpath.backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OtpTokenRepository otpTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    @Value("${otp.expiry.minutes}")
    private int otpExpiryMinutes;

    public AuthService(UserRepository userRepository, OtpTokenRepository otpTokenRepository,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
                       AuthenticationManager authenticationManager, EmailService emailService) {
        this.userRepository = userRepository;
        this.otpTokenRepository = otpTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
        this.emailService = emailService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Role role = Role.STUDENT;
        if (request.getRole() != null && request.getRole().equalsIgnoreCase("ADMIN")) {
            role = Role.ADMIN;
        }

        // Admin accounts are auto-approved, students need approval
        Status status = (role == Role.ADMIN) ? Status.APPROVED : Status.PENDING;

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .status(status)
                .build();

        user = userRepository.save(user);

        // For ADMIN: give token immediately. For STUDENT: don't give token (pending)
        if (role == Role.ADMIN) {
            String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());
            return AuthResponse.builder()
                    .token(token).name(user.getName()).email(user.getEmail())
                    .role(user.getRole().name()).status(user.getStatus().name())
                    .userId(user.getId())
                    .message("Admin registration successful").otpRequired(false).build();
        }

        // Student: registered but pending approval
        return AuthResponse.builder()
                .name(user.getName()).email(user.getEmail())
                .role(user.getRole().name()).status(Status.PENDING.name())
                .userId(user.getId())
                .message("Registration successful! Waiting for admin approval.")
                .otpRequired(false).build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check user status
        if (user.getStatus() == Status.PENDING) {
            return AuthResponse.builder()
                    .email(user.getEmail()).role(user.getRole().name())
                    .status(Status.PENDING.name())
                    .message("Your account is pending admin approval. Please wait.")
                    .otpRequired(false).build();
        }

        if (user.getStatus() == Status.REJECTED) {
            return AuthResponse.builder()
                    .email(user.getEmail()).role(user.getRole().name())
                    .status(Status.REJECTED.name())
                    .message("Your registration request was rejected by admin.")
                    .otpRequired(false).build();
        }

        // Status is APPROVED — issue JWT directly for both admin and student
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());

        return AuthResponse.builder()
                .token(token).name(user.getName()).email(user.getEmail())
                .role(user.getRole().name()).status(user.getStatus().name())
                .userId(user.getId())
                .message("Login successful").otpRequired(false).build();
    }

    @Transactional
    public AuthResponse verifyAdminOtp(OtpVerifyRequest request) {
        OtpToken otpToken = otpTokenRepository
                .findTopByEmailAndPurposeAndUsedFalseOrderByIdDesc(request.getEmail(), "LOGIN_VERIFY")
                .orElseThrow(() -> new RuntimeException("No OTP found. Please login again."));

        if (otpToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP has expired. Please login again.");
        }
        if (!otpToken.getOtp().equals(request.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }

        otpToken.setUsed(true);
        otpTokenRepository.save(otpToken);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());

        return AuthResponse.builder()
                .token(token).name(user.getName()).email(user.getEmail())
                .role(user.getRole().name()).status(user.getStatus().name())
                .userId(user.getId())
                .message("Admin login verified successfully").otpRequired(false).build();
    }

    public ApiResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("No account found with this email"));

        String otp = generateOtp();
        saveOtp(user.getEmail(), otp, "FORGOT_PASSWORD");
        emailService.sendOtpEmail(user.getEmail(), otp, "Password Reset");

        return ApiResponse.success("OTP sent to your email for password reset");
    }

    @Transactional
    public ApiResponse resetPassword(ResetPasswordRequest request) {
        OtpToken otpToken = otpTokenRepository
                .findTopByEmailAndPurposeAndUsedFalseOrderByIdDesc(request.getEmail(), "FORGOT_PASSWORD")
                .orElseThrow(() -> new RuntimeException("No OTP found. Please request a new one."));

        if (otpToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP has expired. Please request a new one.");
        }
        if (!otpToken.getOtp().equals(request.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }

        otpToken.setUsed(true);
        otpTokenRepository.save(otpToken);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        emailService.sendPasswordResetConfirmation(user.getEmail());

        return ApiResponse.success("Password reset successfully. You can now login with your new password.");
    }

    private String generateOtp() {
        return String.format("%06d", new Random().nextInt(999999));
    }

    private void saveOtp(String email, String otp, String purpose) {
        OtpToken token = OtpToken.builder()
                .email(email).otp(otp).purpose(purpose)
                .expiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes))
                .used(false).build();
        otpTokenRepository.save(token);
    }
}
