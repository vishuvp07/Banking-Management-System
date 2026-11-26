
package com.sprint.bank.controller;

import com.sprint.bank.service.*;
import com.sprint.bank.dto.*;
import com.sprint.bank.entity.*;
import com.sprint.bank.exception.BankingException;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;

import java.util.*;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService service;
    private final AccountService accounts;

    public TransactionController(TransactionService s, AccountService a) {
        service = s;
        accounts = a;
    }

    @GetMapping("/history")
    public String history(Authentication a, Model m) {
        m.addAttribute("transactions", service.history(a.getName()));
        return "transaction/history";
    }

    @GetMapping("/{action}/{id}")
    public String form(
            @PathVariable String action,
            @PathVariable Long id,
            Authentication a,
            Model m) {

        if (!action.equals("deposit") && !action.equals("withdraw")) {
            return "redirect:/accounts";
        }

        m.addAttribute("account", accounts.owned(a.getName(), id));
        m.addAttribute("action", action);

        return "transaction/money";
    }

    @PostMapping("/{action}/{id}")
    public String money(
            @PathVariable String action,
            @PathVariable Long id,
            Authentication a,
            Model m,
            @RequestParam java.math.BigDecimal amount) {

        if (!action.equals("deposit") && !action.equals("withdraw")) {
            return "redirect:/accounts";
        }

        Account account = accounts.owned(a.getName(), id);

        try {
            MoneyRequest r = new MoneyRequest();
            r.setAmount(amount);

            if (action.equals("deposit")) {
                service.deposit(a.getName(), id, r);
            } else {
                service.withdraw(a.getName(), id, r);
            }

            return "redirect:/accounts";

        } catch (BankingException ex) {
            m.addAttribute("account", account);
            m.addAttribute("action", action);
            m.addAttribute("error", ex.getMessage());
            m.addAttribute("amount", amount);

            return "transaction/money";
        }
    }

    @GetMapping("/transfer")
    public String transferPage(Authentication a, Model m) {
        m.addAttribute("accounts", accounts.mine(a.getName()));
        return "transaction/transfer";
    }

    @PostMapping("/transfer")
    public String transfer(
            Authentication a,
            @RequestParam String fromAccount,
            @RequestParam String toAccount,
            @RequestParam java.math.BigDecimal amount,
            Model m) {

        TransferRequest r = new TransferRequest();
        r.setFromAccount(fromAccount);
        r.setToAccount(toAccount);
        r.setAmount(amount);

        try {
            service.transfer(a.getName(), r);

            return "redirect:/transactions/history?success";

        } catch (BankingException ex) {

            m.addAttribute("accounts", accounts.mine(a.getName()));
            m.addAttribute("error", ex.getMessage());
            m.addAttribute("fromAccount", fromAccount);
            m.addAttribute("toAccount", toAccount);
            m.addAttribute("amount", amount);

            return "transaction/transfer";
        }
    }

    @PostMapping("/api/transfers")
    @ResponseBody
    public ResponseEntity<?> apiTransfer(
            Authentication a,
            @Valid @RequestBody TransferRequest r) {

        service.transfer(a.getName(), r);

        return ResponseEntity.ok(
                Map.of("message", "Transfer successful")
        );
    }
}
