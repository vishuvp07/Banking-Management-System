package com.sprint.bank.controller;

import com.sprint.bank.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/customer")
public class CustomerController {
    private final CustomerService customers;
    private final AccountService accounts;
    private final TransactionService transactions;

    public CustomerController(CustomerService c, AccountService a, TransactionService t) {
        customers = c;
        accounts = a;
        transactions = t;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication a, Model m) {
        m.addAttribute("profile", customers.get(a.getName()));
        m.addAttribute("accounts", accounts.mine(a.getName()));
        m.addAttribute("transactions", transactions.history(a.getName()).stream().limit(6).toList());
        return "customer/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication a, Model m) {
        m.addAttribute("profile", customers.get(a.getName()));
        return "customer/profile";
    }

    @PostMapping("/profile")
    public String update(Authentication a, @RequestParam String fullName, @RequestParam String phone, @RequestParam String address) {
        customers.update(a.getName(), fullName, phone, address);
        return "redirect:/customer/profile?updated";
    }
}
