
package com.onlinelearning.online_learning_platform.service;

import com.onlinelearning.online_learning_platform.model.User;
import com.onlinelearning.online_learning_platform.model.Role;
import com.onlinelearning.online_learning_platform.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection for database and password services.
    public RegistrationService(UserRepository userRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Registers a new user and saves their information.
    public User registerUser(String fullName, String email, String password) {

        // Prevent users from registering with an existing email.
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }

        // Create a new user account.
        User user = new User();

        user.setFullName(fullName);
        user.setEmail(email);

        // Encrypt the password before saving it.
        user.setPassword(passwordEncoder.encode(password));

        // All new registrations receive the STUDENT role.
        user.setRole(Role.STUDENT);

        // Save the new user in the database.
        return userRepository.save(user);
    }
}
