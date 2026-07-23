package com.nepse.tracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disabled for local development ease
                .authorizeHttpRequests(auth -> auth
                        // Allow anyone to see the home page, CSS, and JS
                        .requestMatchers("/", "/css/**", "/js/**", "/images/**").permitAll()
                        // Require login for everything else (dashboard, portfolio, etc.)
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2
                        // THIS IS THE FIX: Forces unauthorized users back to the Welcome page instead of a white error screen
                        .loginPage("/")
                        // When Google login succeeds, send them to the dashboard
                        .defaultSuccessUrl("/dashboard", true)
                )
                .logout(logout -> logout
                        // When they log out, send them back to the home page
                        .logoutSuccessUrl("/").permitAll()
                );

        return http.build();
    }
}