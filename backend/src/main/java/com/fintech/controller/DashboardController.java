package com.fintech.controller;

import com.fintech.dto.Dtos;
import com.fintech.model.*;
import com.fintech.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
public class DashboardController {
    private final UserService userService;
    private final BankAccountService bankAccountService;

    public DashboardController(UserService userService, BankAccountService bankAccountService) {
        this.userService = userService;
        this.bankAccountService = bankAccountService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/")
    public String home() { return "redirect:/dashboard"; }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        List<BankAccount> accounts = bankAccountService.getUserAccounts(user);
        model.addAttribute("user", user);
        model.addAttribute("accounts", accounts);
        if (!accounts.isEmpty()) {
            model.addAttribute("recentTransactions",
                    bankAccountService.getRecentTransactions(accounts.get(0), 5));
            model.addAttribute("primaryAccount", accounts.get(0));
        }
        return "dashboard/home";
    }

    @GetMapping("/accounts")
    public String accounts(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        model.addAttribute("user", user);
        model.addAttribute("accounts", bankAccountService.getUserAccounts(user));
        return "account/list";
    }

    @GetMapping("/accounts/{id}/transactions")
    public String transactions(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        BankAccount account = bankAccountService.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        model.addAttribute("user", user);
        model.addAttribute("account", account);
        model.addAttribute("transactions", bankAccountService.getAllTransactions(account));
        return "transaction/list";
    }

    @GetMapping("/transfer")
    public String transferPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        model.addAttribute("user", user);
        model.addAttribute("accounts", bankAccountService.getUserAccounts(user));
        model.addAttribute("transferRequest", new Dtos.TransferRequest());
        return "transfer/form";
    }

    @PostMapping("/transfer")
    public String processTransfer(@Valid @ModelAttribute("transferRequest") Dtos.TransferRequest request,
                                  BindingResult result,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  Model model, RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(userDetails);
        if (result.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("accounts", bankAccountService.getUserAccounts(user));
            return "transfer/form";
        }
        try {
            BankAccount from = bankAccountService.findById(request.getFromAccountId())
                    .orElseThrow(() -> new RuntimeException("Source account not found"));
            bankAccountService.transfer(from, request.getReceiverAccountNumber(),
                    request.getAmount(), request.getDescription());
            redirectAttributes.addFlashAttribute("success",
                    "Transfer of $" + request.getAmount() + " completed successfully!");
            return "redirect:/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", user);
            model.addAttribute("accounts", bankAccountService.getUserAccounts(user));
            return "transfer/form";
        }
    }

    @GetMapping("/deposit")
    public String depositPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        model.addAttribute("user", user);
        model.addAttribute("accounts", bankAccountService.getUserAccounts(user));
        model.addAttribute("depositRequest", new Dtos.DepositRequest());
        return "transaction/deposit";
    }

    @PostMapping("/deposit")
    public String processDeposit(@Valid @ModelAttribute("depositRequest") Dtos.DepositRequest request,
                                 BindingResult result,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model, RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(userDetails);
        if (result.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("accounts", bankAccountService.getUserAccounts(user));
            return "transaction/deposit";
        }
        try {
            BankAccount account = bankAccountService.findById(request.getAccountId())
                    .orElseThrow(() -> new RuntimeException("Account not found"));
            bankAccountService.deposit(account, request.getAmount(), request.getDescription());
            redirectAttributes.addFlashAttribute("success",
                    "Deposit of $" + request.getAmount() + " successful!");
            return "redirect:/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", user);
            model.addAttribute("accounts", bankAccountService.getUserAccounts(user));
            return "transaction/deposit";
        }
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        model.addAttribute("user", user);
        model.addAttribute("accounts", bankAccountService.getUserAccounts(user));
        return "dashboard/profile";
    }
}
