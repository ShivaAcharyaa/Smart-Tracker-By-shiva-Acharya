package com.nepse.tracker.service;

import com.nepse.tracker.entity.User;
import com.nepse.tracker.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * This method handles saving the Google user into our MySQL database.
     * It checks if the email already exists to prevent duplicate accounts.
     */
    public User processOAuthPostLogin(String email, String name, String googleId, String avatarUrl) {

        Optional<User> existUser = userRepository.findByEmail(email);

        // If user does not exist in our database, create a new one
        if (existUser.isEmpty()) {
            User newUser = User.builder()
                    .email(email)
                    .name(name)
                    .googleId(googleId)
                    .avatarUrl(avatarUrl)
                    .build();

            log.info("New Google user registered: {}", email);
            return userRepository.save(newUser);
        }

        // If user already exists, just return the existing user
        log.debug("Existing Google user logged in: {}", email);
        return existUser.get();
    }
}