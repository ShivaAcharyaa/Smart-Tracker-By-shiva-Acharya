package com.nepse.tracker.controller;

import com.nepse.tracker.service.PortfolioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private PortfolioService portfolioService;

    // Serves the public landing page
    @GetMapping("/")
    public String index() {
        return "index";
    }

    // Serves the protected dashboard (Requires Google Login)
    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal OAuth2User principal) {
        // 1. If the user isn't logged in, kick them back to the home page!
        if (principal == null) {
            return "redirect:/";
        }

        // 2. If they are logged in, safely extract the data
        String email = principal.getAttribute("email");
        model.addAttribute("userName", principal.getAttribute("name"));
        model.addAttribute("userEmail", email);
        model.addAttribute("userAvatar", principal.getAttribute("picture"));

        // 3. Fetch their specific portfolios safely
        model.addAttribute("portfolios", portfolioService.getUserPortfolios(email));

        return "dashboard";
    }
}