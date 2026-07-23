package com.nepse.tracker.controller;

import com.nepse.tracker.entity.Portfolio;
import com.nepse.tracker.service.PortfolioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/analysis")
public class AnalysisController {

    private final PortfolioService portfolioService;

    public AnalysisController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping
    public String viewAnalysisModule(Model model, @AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) return "redirect:/";

        String email = principal.getAttribute("email");

        // Pass portfolios to the dropdown
        List<Portfolio> portfolios = portfolioService.getUserPortfolios(email);
        model.addAttribute("portfolios", portfolios);

        // Pass user profile data to the sidebar
        model.addAttribute("userName", principal.getAttribute("name"));
        model.addAttribute("userEmail", email);
        model.addAttribute("userAvatar", principal.getAttribute("picture"));

        return "analysis";
    }
}