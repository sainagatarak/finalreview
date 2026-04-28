package com.careerpath.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "otp_tokens")
public class OtpToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String otp;

    @Column(nullable = false)
    private String purpose;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private Boolean used;

    public OtpToken() {}

    @PrePersist
    protected void onCreate() { if (used == null) used = false; }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public Boolean getUsed() { return used; }
    public void setUsed(Boolean used) { this.used = used; }

    public static OtpTokenBuilder builder() { return new OtpTokenBuilder(); }

    public static class OtpTokenBuilder {
        private String email, otp, purpose;
        private LocalDateTime expiresAt;
        private Boolean used;

        public OtpTokenBuilder email(String v) { this.email = v; return this; }
        public OtpTokenBuilder otp(String v) { this.otp = v; return this; }
        public OtpTokenBuilder purpose(String v) { this.purpose = v; return this; }
        public OtpTokenBuilder expiresAt(LocalDateTime v) { this.expiresAt = v; return this; }
        public OtpTokenBuilder used(Boolean v) { this.used = v; return this; }

        public OtpToken build() {
            OtpToken t = new OtpToken();
            t.email = this.email; t.otp = this.otp; t.purpose = this.purpose;
            t.expiresAt = this.expiresAt; t.used = this.used;
            return t;
        }
    }
}
