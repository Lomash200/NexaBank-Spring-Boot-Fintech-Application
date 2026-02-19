package com.fintech.security;

import com.fintech.model.BankAccount;
import com.fintech.model.User;
import com.fintech.repository.UserRepository;
import com.fintech.service.BankAccountService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.Map;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final BankAccountService bankAccountService;

    public OAuth2SuccessHandler(JwtTokenProvider jwtTokenProvider, UserRepository userRepository,
                                BankAccountService bankAccountService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userRepository = userRepository;
        this.bankAccountService = bankAccountService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        Map<String, Object> attrs = oAuth2User.getAttributes();

        String email = (String) attrs.get("email");
        String name = (String) attrs.get("name");
        String googleId = (String) attrs.get("sub");
        String picture = (String) attrs.get("picture");

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setFullName(name);
            newUser.setGoogleId(googleId);
            newUser.setAvatarUrl(picture);
            newUser.setEmailVerified(true);
            User saved = userRepository.save(newUser);
            // Auto-create savings account for new users
            bankAccountService.createAccount(saved, BankAccount.AccountType.SAVINGS);
            return saved;
        });

        user.setGoogleId(googleId);
        user.setAvatarUrl(picture);
        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(email);
        Cookie cookie = new Cookie("jwt", token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(86400);
        response.addCookie(cookie);

        getRedirectStrategy().sendRedirect(request, response, "/dashboard");
    }
}
