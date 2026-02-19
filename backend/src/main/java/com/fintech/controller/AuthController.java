package com.fintech.controller;

import com.fintech.dto.Dtos;
import com.fintech.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout, Model model) {
        if (error != null) model.addAttribute("error", "Invalid credentials. Please try again.");
        if ("oauth".equals(error)) model.addAttribute("error", "Google sign-in failed. Please try again.");
        if (logout != null) model.addAttribute("success", "You have been signed out successfully.");
        model.addAttribute("loginRequest", new Dtos.LoginRequest());
        return "auth/login";
    }

    @PostMapping("/login")
    public String processLogin(@Valid @ModelAttribute("loginRequest") Dtos.LoginRequest request,
                               BindingResult result, HttpServletResponse response,
                               Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "auth/login";
        try {
            String token = authService.login(request);
            authService.setJwtCookie(response, token);
            return "redirect:/dashboard";
        } catch (BadCredentialsException e) {
            model.addAttribute("error", "Invalid email or password.");
            return "auth/login";
        } catch (Exception e) {
            model.addAttribute("error", "Login failed: " + e.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("signupRequest", new Dtos.SignupRequest());
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String processSignup(@Valid @ModelAttribute("signupRequest") Dtos.SignupRequest request,
                                BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "auth/signup";
        try {
            authService.signup(request);
            redirectAttributes.addFlashAttribute("success", "Account created! Please login.");
            return "redirect:/auth/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/signup";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        authService.clearJwtCookie(response);
        return "redirect:/auth/login?logout=true";
    }
}
