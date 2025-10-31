package com.example.expensesplitter.controller;

import com.example.expensesplitter.dto.AuthRequest;
import com.example.expensesplitter.dto.AuthResponse;
import com.example.expensesplitter.dto.RegisterRequest;
import com.example.expensesplitter.security.JwtUtil;
import com.example.expensesplitter.service.UserService;
import org.springframework.http.ResponseEntity;
//import org.springframework.security.authentication.AuthenticationManager; // not used here
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(
	    origins = "http://localhost:8081",
	    allowCredentials = "true"
	)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserService userService, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (req.getName() == null || req.getEmail() == null || req.getPassword() == null) {
            return ResponseEntity.badRequest().body("Missing fields");
        }
        try {
            var u = userService.register(req.getName(), req.getEmail(), req.getPassword());
            return ResponseEntity.ok(u);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        var user = userService.findByEmail(req.getEmail());
        if (user == null) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
        String token = jwtUtil.generateToken(user.getEmail());
        return ResponseEntity.ok(new AuthResponse(token));
    }
}
