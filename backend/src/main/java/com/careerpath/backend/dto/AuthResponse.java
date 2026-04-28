package com.careerpath.backend.dto;

public class AuthResponse {
    private String token;
    private String name;
    private String email;
    private String role;
    private String status;
    private Long userId;
    private String message;
    private boolean otpRequired;

    public AuthResponse() {}

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public boolean isOtpRequired() { return otpRequired; }
    public void setOtpRequired(boolean otpRequired) { this.otpRequired = otpRequired; }

    public static AuthResponseBuilder builder() { return new AuthResponseBuilder(); }

    public static class AuthResponseBuilder {
        private String token, name, email, role, status, message;
        private Long userId;
        private boolean otpRequired;

        public AuthResponseBuilder token(String v) { this.token = v; return this; }
        public AuthResponseBuilder name(String v) { this.name = v; return this; }
        public AuthResponseBuilder email(String v) { this.email = v; return this; }
        public AuthResponseBuilder role(String v) { this.role = v; return this; }
        public AuthResponseBuilder status(String v) { this.status = v; return this; }
        public AuthResponseBuilder userId(Long v) { this.userId = v; return this; }
        public AuthResponseBuilder message(String v) { this.message = v; return this; }
        public AuthResponseBuilder otpRequired(boolean v) { this.otpRequired = v; return this; }

        public AuthResponse build() {
            AuthResponse r = new AuthResponse();
            r.token = this.token; r.name = this.name; r.email = this.email;
            r.role = this.role; r.status = this.status; r.userId = this.userId;
            r.message = this.message; r.otpRequired = this.otpRequired;
            return r;
        }
    }
}
