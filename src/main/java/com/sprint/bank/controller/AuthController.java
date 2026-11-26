package com.sprint.bank.controller;

import com.sprint.bank.dto.*;
import com.sprint.bank.service.*;
import com.sprint.bank.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;

import java.util.*;

@Controller
public class AuthController {
    private final UserService users;
    private final PasswordResetService reset;
    private final JwtUtil jwt;

    public AuthController(UserService u, PasswordResetService r, JwtUtil j) {
        users = u;
        reset = r;
        jwt = j;
    }

    @PostMapping("/register")
    public String registerPage(@Valid @ModelAttribute RegisterRequest r, Model m) {
        try {
            users.register(r);
            return "redirect:/login?registered";
        } catch (Exception e) {
            m.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @PostMapping("/api/auth/register")
    @ResponseBody
    public ResponseEntity<?> registerApi(@Valid @RequestBody RegisterRequest r) {
        var u = users.register(r);
        return ResponseEntity.ok(Map.of("message", "Registration successful", "email", u.getEmail()));
    }

    @PostMapping("/api/auth/login")
    @ResponseBody
    public ResponseEntity<?> loginApi(@RequestBody Map<String, String> r, org.springframework.security.authentication.AuthenticationManager manager) {
        var auth = manager.authenticate(new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(r.get("email"), r.get("password")));
        return ResponseEntity.ok(Map.of("token", jwt.generate(r.get("email"), auth.getAuthorities().toString())));
    }

    @PostMapping("/api/auth/forgot-password")
    @ResponseBody
    public ResponseEntity<?> forgotApi(@RequestBody Map<String, String> r) {
        String token = reset.create(r.get("email"));
        return ResponseEntity.ok(Map.of("message", "Demo reset token created. In production this must be emailed securely.", "demoToken", token));
    }

    @PostMapping("/api/auth/reset-password")
    @ResponseBody
    public ResponseEntity<?> resetApi(@Valid @RequestBody ResetPasswordRequest r) {
        reset.reset(r.getEmail(), r.getToken(), r.getNewPassword());
        return ResponseEntity.ok(Map.of("message", "Password updated"));
    }
}
