package com.anurag.campussync.security;

import com.anurag.campussync.entity.User;
import com.anurag.campussync.enums.Role;
import com.anurag.campussync.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;

    public OAuth2SuccessHandler(UserRepository userRepository, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");
        String provider = determineProvider(request);
        String oauthId = oauthUser.getAttribute("sub") != null
            ? oauthUser.getAttribute("sub")
            : oauthUser.getAttribute("id");

        Optional<User> existingUser = userRepository.findByEmail(email);
        User user;
        if (existingUser.isPresent()) {
            user = existingUser.get();
            if (user.getOauthProvider() == null) {
                user.setOauthProvider(provider);
                user.setOauthId(String.valueOf(oauthId));
                userRepository.save(user);
            }
        } else {
            user = User.builder()
                .email(email)
                .name(name)
                .role(Role.STUDENT)
                .oauthProvider(provider)
                .oauthId(String.valueOf(oauthId))
                .isApproved(false)
                .isActive(true)
                .build();
            userRepository.save(user);
        }

        String token = jwtUtils.generateTokenFromEmail(email);
        String redirectUrl = "http://localhost:5500/pages/oauth-callback.html?token=" + token
            + "&approved=" + user.getIsApproved()
            + "&role=" + user.getRole().name();
        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }

    private String determineProvider(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri.contains("google")) return "GOOGLE";
        if (uri.contains("microsoft")) return "MICROSOFT";
        return "UNKNOWN";
    }
}