
package com.onlinelearning.online_learning_platform.controller;

import com.onlinelearning.online_learning_platform.model.User;
import com.onlinelearning.online_learning_platform.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SettingsController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Connect the user database and password encoder.
    public SettingsController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Display settings and the current user's profile information.
    @GetMapping("/settings")
    public String settings(Model model, Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);
        model.addAttribute("activePage", "settings");

        return "settings";
    }

    // Update the logged-in user's profile.
    @PostMapping("/settings/update-profile")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String email,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        String currentEmail = authentication.getName();

        User user = userRepository.findByEmail(currentEmail)
                .orElse(null);

        if (user == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Your account could not be found.");
            return "redirect:/settings";
        }

        // Check that the submitted details are not empty.
        if (fullName.isBlank() || email.isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Name and email cannot be empty.");
            return "redirect:/settings";
        }

        // Check that the email has a basic valid format.
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Please enter a valid email address.");
            return "redirect:/settings";
        }

        // Prevent users from taking another account's email.
        if (!email.equalsIgnoreCase(currentEmail)
                && userRepository.existsByEmail(email)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "That email address is already registered.");

            return "redirect:/settings";
        }

        // Save the updated profile information.
        user.setFullName(fullName.trim());
        user.setEmail(email.trim());

        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Your profile was updated successfully!");

        if (!email.equalsIgnoreCase(currentEmail)) {
            redirectAttributes.addFlashAttribute(
                    "infoMessage",
                    "Your email changed. Log out and log in again using your new email.");
        }

        return "redirect:/settings";
    }

    // Allow logged-in users to change their passwords.
    @PostMapping("/settings/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (user == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Your account could not be found.");
            return "redirect:/settings";
        }

        // Verify the current password.
        if (!passwordEncoder.matches(
                currentPassword, user.getPassword())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Your current password is incorrect.");

            return "redirect:/settings";
        }

        // Require at least eight characters.
        if (newPassword.length() < 8) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Your new password must contain at least 8 characters.");

            return "redirect:/settings";
        }

        // Confirm that both new password entries match.
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Your new passwords do not match.");

            return "redirect:/settings";
        }

        // Encrypt and save the new password.
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your password has been changed successfully!");

        return "redirect:/settings";
    }
}
