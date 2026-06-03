package com.exam.controller;

import com.exam.model.User;
import com.exam.repo.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) { this.userRepository = userRepository; }

    @PostMapping("/login")
    public Object login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        return userRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password))
                .map(u -> Map.of("status", "ok", "user", u))
                .orElse(Map.of("status", "error", "message", "invalid credentials"));
    }
}
