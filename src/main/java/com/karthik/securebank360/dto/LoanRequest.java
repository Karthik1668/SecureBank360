package com.karthik.securebank360.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class LoanRequest {
    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "1.00", message = "Loan amount must be at least 1.00")
    @DecimalMax(value = "1000000.00", message = "Loan amount cannot exceed 10,00,000")
    @Digits(integer = 7, fraction = 2, message = "Amount can have at most 2 decimal places")
    private BigDecimal amount;

    @NotBlank(message = "Purpose is required")
    @Size(max = 255, message = "Purpose must be at most 255 characters")
    private String purpose;

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}