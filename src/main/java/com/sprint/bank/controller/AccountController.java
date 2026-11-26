package com.sprint.bank.controller;

import com.sprint.bank.service.*;
import com.sprint.bank.dto.*;
import com.sprint.bank.entity.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/accounts")
public class AccountController {
    private final AccountService service;

    public AccountController(AccountService s) {
        service = s;
    }

    @GetMapping
    public String list(Authentication a, Model m) {
        m.addAttribute("accounts", service.mine(a.getName()));
        return "account/list";
    }

    @GetMapping("/open")
    public String openPage() {
        return "account/open";
    }

    @PostMapping("/open")
    public String open(Authentication a, @RequestParam AccountType type) {
        AccountRequest r = new AccountRequest();
        r.setType(type);
        service.open(a.getName(), r);
        return "redirect:/accounts?opened";
    }

    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<?> apiOpen(Authentication a, @Valid @RequestBody AccountRequest r) {
        return ResponseEntity.ok(service.open(a.getName(), r));
    }

    @GetMapping("/api")
    @ResponseBody
    public Object apiList(Authentication a) {
        return service.mine(a.getName());
    }

    @PostMapping("/api/{id}/deposit")
    @ResponseBody
    public ResponseEntity<?> apiDeposit(Authentication a, @PathVariable Long id, @Valid @RequestBody MoneyRequest r, TransactionService tx) {
        return ResponseEntity.ok(tx.deposit(a.getName(), id, r));
    }

    @PostMapping("/api/{id}/withdraw")
    @ResponseBody
    public ResponseEntity<?> apiWithdraw(Authentication a, @PathVariable Long id, @Valid @RequestBody MoneyRequest r, TransactionService tx) {
        return ResponseEntity.ok(tx.withdraw(a.getName(), id, r));
    }
}
