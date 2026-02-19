package com.fintech.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class Dtos {

    public static class SignupRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;

        @Email(message = "Valid email required")
        @NotBlank
        private String email;

        @NotBlank
        @Size(min = 8, message = "Password must be at least 8 characters")
        private String password;

        @NotBlank
        private String confirmPassword;

        private String phone;

        public String getFullName() { return fullName; }
        public String getEmail() { return email; }
        public String getPassword() { return password; }
        public String getConfirmPassword() { return confirmPassword; }
        public String getPhone() { return phone; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public void setEmail(String email) { this.email = email; }
        public void setPassword(String password) { this.password = password; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class LoginRequest {
        @Email @NotBlank
        private String email;
        @NotBlank
        private String password;

        public String getEmail() { return email; }
        public String getPassword() { return password; }
        public void setEmail(String email) { this.email = email; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class TransferRequest {
        @NotBlank(message = "Receiver account number is required")
        private String receiverAccountNumber;

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        private BigDecimal amount;

        private String description;
        private Long fromAccountId;

        public String getReceiverAccountNumber() { return receiverAccountNumber; }
        public BigDecimal getAmount() { return amount; }
        public String getDescription() { return description; }
        public Long getFromAccountId() { return fromAccountId; }
        public void setReceiverAccountNumber(String r) { this.receiverAccountNumber = r; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public void setDescription(String description) { this.description = description; }
        public void setFromAccountId(Long fromAccountId) { this.fromAccountId = fromAccountId; }
    }

    public static class DepositRequest {
        @NotNull @Positive
        private BigDecimal amount;
        private String description;
        private Long accountId;

        public BigDecimal getAmount() { return amount; }
        public String getDescription() { return description; }
        public Long getAccountId() { return accountId; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public void setDescription(String description) { this.description = description; }
        public void setAccountId(Long accountId) { this.accountId = accountId; }
    }
}
