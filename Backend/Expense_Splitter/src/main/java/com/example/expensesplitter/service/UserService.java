package com.example.expensesplitter.service;

import com.example.expensesplitter.entity.User;
import com.example.expensesplitter.repository.UserRepository;

//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register a new user
    public User register(String name, String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use");
        }

        User user = User.builder()
                .name(name)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .build();

        return userRepository.save(user);
    }

    // List all users
    public List<User> listAll() {
        return userRepository.findAll();
    }

    // Find by ID
    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }

    // Update a user
    public User update(String id, String name, String email) {
        var u = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setName(name);
        u.setEmail(email);
        return userRepository.save(u);
    }

    // Delete user
    public void delete(String id) {
        userRepository.deleteById(id);
    }

    // For Spring Security authentication
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var optional = userRepository.findByEmail(email);
        if (optional.isEmpty()) {
            throw new UsernameNotFoundException("User not found");
        }

        var u = optional.get();

        // ⚠️ FIX: Use fully qualified Spring Security User class
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())
                .password(u.getPasswordHash())
                .authorities("USER")
                .build();
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }
}
