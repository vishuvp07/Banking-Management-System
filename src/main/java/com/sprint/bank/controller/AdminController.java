package com.sprint.bank.controller;

import com.sprint.bank.service.*;
import com.sprint.bank.entity.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminService admin;

    public AdminController(AdminService a) {
        admin = a;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model m) {
        m.addAttribute("customers", admin.customers());
        m.addAttribute("accounts", admin.accounts());
        m.addAttribute("transactions", admin.filter(null, null, null).stream().limit(8).toList());
        return "admin/dashboard";
    }

    @GetMapping("/customers")
    public String customers(Model m) {
        m.addAttribute("customers", admin.customers());
        return "admin/customers";
    }

    @GetMapping("/accounts")
    public String accounts(Model m) {
        m.addAttribute("accounts", admin.accounts());
        return "admin/accounts";
    }

    @PostMapping("/accounts/{id}/status")
    public String status(@PathVariable Long id, @RequestParam AccountStatus status) {
        admin.status(id, status);
        return "redirect:/admin/accounts?updated";
    }

    @GetMapping("/transactions")
    public String transactions(@RequestParam(required = false) String type, @RequestParam(required = false) String from, @RequestParam(required = false) String to, Model m) {
        m.addAttribute("transactions", admin.filter(type, from, to));
        m.addAttribute("type", type);
        m.addAttribute("from", from);
        m.addAttribute("to", to);
        return "admin/transactions";
    }
}
