package com.fintech.config;

import com.fintech.model.*;
import com.fintech.repository.*;
import com.fintech.service.BankAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final BankAccountService bankAccountService;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, BankAccountService bankAccountService,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bankAccountService = bankAccountService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        // Demo User
        User user = new User();
        user.setFullName("Alex Johnson");
        user.setEmail("demo@fintech.com");
        user.setPassword(passwordEncoder.encode("password123"));
        user.setPhone("+1-555-0123");
        user.setEmailVerified(true);
        User saved = userRepository.save(user);

        BankAccount savings = bankAccountService.createAccount(saved, BankAccount.AccountType.SAVINGS);
        BankAccount checking = bankAccountService.createAccount(saved, BankAccount.AccountType.CHECKING);

        bankAccountService.deposit(savings, new BigDecimal("15000.00"), "Initial deposit");
        bankAccountService.deposit(checking, new BigDecimal("3500.50"), "Initial deposit");
        bankAccountService.deposit(savings, new BigDecimal("2500.00"), "Salary - March 2025");
        bankAccountService.transfer(savings, checking.getAccountNumber(), new BigDecimal("500.00"), "Monthly allowance");

        // Admin User
        User admin = new User();
        admin.setFullName("Admin User");
        admin.setEmail("admin@fintech.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(User.Role.ADMIN);
        admin.setEmailVerified(true);
        userRepository.save(admin);

        System.out.println("✅ Demo data seeded!");
        System.out.println("📧 Login: demo@fintech.com | Password: password123");
        System.out.println("📧 Admin: admin@fintech.com | Password: admin123");
    }
}
