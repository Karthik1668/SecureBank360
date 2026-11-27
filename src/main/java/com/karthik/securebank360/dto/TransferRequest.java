package com.karthik.securebank360.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class TransferRequest {
    @NotBlank(message = "From account number is required")
    @Pattern(regexp = "^\\d{10}$", message = "Account number must be exactly 10 digits")
    private String fromAccountNumber;

    @NotBlank(message = "Recipient account number or UPI ID is required")
    @Pattern(
        regexp = "^(\\d{10}|[a-zA-Z0-9._-]+@securebank360)$",
        message = "Enter a valid 10-digit account number or @securebank360 UPI ID"
    )
    private String toAccountNumber;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Transfer amount must be at least 0.01")
    @DecimalMax(value = "100000.00", message = "Transfer amount cannot exceed 1,00,000")
    @Digits(integer = 6, fraction = 2, message = "Amount can have at most 2 decimal places")
    private BigDecimal amount;

    @Size(max = 255, message = "Description must be at most 255 characters")
    private String description;

    @NotBlank(message = "UPI PIN is required")
    @Pattern(regexp = "^\\d{6}$", message = "UPI PIN must be exactly 6 digits")
    private String upiPin;

    public String getFromAccountNumber() { return fromAccountNumber; }
    public void setFromAccountNumber(String fromAccountNumber) { this.fromAccountNumber = fromAccountNumber; }
    public String getToAccountNumber() { return toAccountNumber; }
    public void setToAccountNumber(String toAccountNumber) { this.toAccountNumber = toAccountNumber; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getUpiPin() { return upiPin; }
    public void setUpiPin(String upiPin) { this.upiPin = upiPin; }
}