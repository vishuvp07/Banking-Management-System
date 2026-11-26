package com.sprint.bank.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;

@Controller
public class PageController {
    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String register() {
        return "auth/register";
    }

    @GetMapping("/forgot-password")
    public String forgot() {
        return "auth/forgot-password";
    }

    @GetMapping("/reset-password")
    public String reset() {
        return "auth/reset-password";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication a) {
        return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN")) ? "redirect:/admin/dashboard" : "redirect:/customer/dashboard";
    }
}
