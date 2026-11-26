package com.sprint.bank.dto;

import jakarta.validation.constraints.*;

public class ResetPasswordRequest {
    @NotBlank
    @Email
    private String email;
    @NotBlank
    private String token;
    @NotBlank
    @Size(min = 8)
    private String newPassword;

    public String getEmail() {
        return email;
    }

    public void setEmail(String v) {
        email = v;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String v) {
        token = v;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String v) {
        newPassword = v;
    }
}
