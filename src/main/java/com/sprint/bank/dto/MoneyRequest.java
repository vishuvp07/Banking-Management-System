package com.sprint.bank.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class MoneyRequest {
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;
    private String description;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal v) {
        amount = v;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String v) {
        description = v;
    }
}
