package com.drugsenseai.service;

import com.drugsenseai.model.User;
import com.drugsenseai.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;

    // Removed dependency on PasswordEncoder

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Registers a new user. Performs a simple existence check.
     * The password is saved as plain text (NO HASHING).
     * @param user The user object with email and plain-text password.
     * @return The saved User object.
     */
    public User register(User user) {
        // Check if a user with this email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        // Save the plain-text password
        return userRepository.save(user);
    }

    /**
     * Logs in a user by checking their email and plain-text password.
     * (NO PASSWORD ENCODER is used).
     * @param email The user's email.
     * @param password The user's plain-text password.
     * @return The User object if credentials are correct.
     */
    public User login(String email, String password) {
        // Find the user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: User not found with email: " + email));

        // Check if the provided plain-text password matches the stored plain-text password
        if (user.getPassword().equals(password)) {
            // Passwords match, return the user object
            return user;
        } else {
            // Passwords do not match
            throw new RuntimeException("Error: Invalid password.");
        }
    }
}