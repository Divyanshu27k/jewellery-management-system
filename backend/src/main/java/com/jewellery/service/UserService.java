package com.jewellery.service;

import com.jewellery.model.User;
import com.jewellery.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User createUser(User user) {
        if (userRepository.findByUsername(user.getUsername().toLowerCase()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        user.setUsername(user.getUsername().toLowerCase());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public User updateUser(String id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRole(userDetails.getRole());
        user.setActive(userDetails.isActive());

        // Only update username if it's different and not taken
        if (!user.getUsername().equalsIgnoreCase(userDetails.getUsername())) {
            if (userRepository.findByUsername(userDetails.getUsername().toLowerCase()).isPresent()) {
                throw new RuntimeException("Username already exists");
            }
            user.setUsername(userDetails.getUsername().toLowerCase());
        }

        // Only update password if provided
        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        }

        return userRepository.save(user);
    }

    public void deleteUser(String id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }

        // Prevent deleting the last admin if needed, but for now simple delete
        userRepository.deleteById(id);
    }

    public User toggleActiveStatus(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(!user.isActive());
        return userRepository.save(user);
    }
}
