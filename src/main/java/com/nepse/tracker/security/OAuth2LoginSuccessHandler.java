package com.nepse.tracker.security;

import com.nepse.tracker.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Autowired
    private UserService userService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws ServletException, IOException {

        // Extract the Google user details from the authentication object
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();

        // Google uses these specific keys for user data
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String googleId = oauth2User.getAttribute("sub"); // 'sub' is Google's unique ID for the user
        String avatarUrl = oauth2User.getAttribute("picture");

        // Pass the data to our UserService to save in MySQL
        userService.processOAuthPostLogin(email, name, googleId, avatarUrl);
        this.setAlwaysUseDefaultTargetUrl(true);
        // Finally, redirect the user to the dashboard
        this.setDefaultTargetUrl("/dashboard");
        super.onAuthenticationSuccess(request, response, authentication);
    }
}