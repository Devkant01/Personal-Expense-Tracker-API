package com.expense_tracker.backend.controller;

import com.expense_tracker.backend.dto.LoginRequest;
import com.expense_tracker.backend.dto.SignupRequest;
import com.expense_tracker.backend.model.User;
import com.expense_tracker.backend.repository.UserRepository;
import com.expense_tracker.backend.service.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class AuthController {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest req) {
        if (userRepository.findByEmail(req.email()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
        }
        User user = new User();
        user.setEmail(req.email());
        user.setName(req.name());
        user.setPassword(req.password());
        userRepository.save(user);
        String token = jwtService.generateToken(user.getEmail());
        return ResponseEntity.ok(Map.of("token", token, "message", "Signup successful"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        System.out.println("here we are"+ req);
        return userRepository.findByEmail(req.email())
                .map(user -> {
                    if (!user.checkPassword(req.password())) {
                        return ResponseEntity.badRequest().body(Map.of("error", "Invalid password"));
                    }
                    String token = jwtService.generateToken(user.getEmail());
                    return ResponseEntity.ok(Map.of("token", token, "message", "Login successful"));
                })
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "User not found")));
    }
}
