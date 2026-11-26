package com.sprint.bank.dto;

import com.sprint.bank.entity.AccountType;
import jakarta.validation.constraints.NotNull;

public class AccountRequest {
    @NotNull
    private AccountType type;

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType v) {
        type = v;
    }
}
