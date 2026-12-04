package org.pvtg10.pvtg10.Services;

import org.pvtg10.pvtg10.Models.User;
import org.pvtg10.pvtg10.Repositorys.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UserService {
    @Autowired
    UserRepository userRepository;

    @Autowired
    private LoggingService loggingService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User addUser(String username, String password, boolean admin) {
        User user = new User(true);

        user.setUsername(username);
        user.setPassword(password);
        userRepository.save(user);

        return user;
    }

    public void changeUsername(Long userId, String newUsername, User currentUser) {
        if (!currentUser.getAdminRights() && !currentUser.getId().equals(userId)) {
            throw new SecurityException("Unauthorized to change username.");
        }

        // Validate new username
        if (newUsername == null || newUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty.");
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        user.setUsername(newUsername);
        userRepository.save(user);
        loggingService.logChangeUsername(currentUser, user);
    }

    public void changePassword(Long userId, String newPassword, User currentUser, String currentPassword) {
        if (!currentUser.getAdminRights() && !currentUser.getId().equals(userId)) {
            throw new SecurityException("Unauthorized to change password.");
        }

        // Validate current password
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new SecurityException("Current password is incorrect.");
        }

        // Validate new password (e.g., check length, complexity)
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        loggingService.logChangePassword(currentUser, user);
    }

}
