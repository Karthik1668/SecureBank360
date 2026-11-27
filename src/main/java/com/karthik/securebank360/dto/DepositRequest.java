package com.karthik.securebank360.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class DepositRequest {
    @NotNull(message = "Deposit amount is required")
    @DecimalMin(value = "0.01", message = "Deposit amount must be at least 0.01")
    @DecimalMax(value = "1000000.00", message = "Deposit amount cannot exceed 10,00,000")
    @Digits(integer = 7, fraction = 2, message = "Amount can have at most 2 decimal places")
    private BigDecimal amount;

    @Size(max = 255, message = "Description must be at most 255 characters")
    private String description;

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}