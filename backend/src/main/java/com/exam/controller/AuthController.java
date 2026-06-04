package com.exam.controller;

import com.exam.model.User;
import com.exam.repo.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public Object login(@RequestBody Map<String, String> body) {
        String username = trim(body.get("username"));
        String password = body.get("password");
        return userRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password))
                .map(u -> Map.of("status", "ok", "user", toPublicUser(u)))
                .orElse(Map.of("status", "error", "message", "用户名或密码错误"));
    }

    @PostMapping("/register")
    public Object register(@RequestBody Map<String, String> body) {
        String username = trim(body.get("username"));
        String password = body.get("password");
        String confirm = body.get("confirmPassword");

        if (username == null || username.length() < 3 || username.length() > 50) {
            return Map.of("status", "error", "message", "用户名长度需为 3～50 个字符");
        }
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            return Map.of("status", "error", "message", "用户名仅支持字母、数字和下划线");
        }
        if (password == null || password.length() < 6) {
            return Map.of("status", "error", "message", "密码至少 6 位");
        }
        if (!password.equals(confirm)) {
            return Map.of("status", "error", "message", "两次输入的密码不一致");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            return Map.of("status", "error", "message", "用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole("USER");
        User saved = userRepository.save(user);
        return Map.of("status", "ok", "user", toPublicUser(saved));
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static Map<String, Object> toPublicUser(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("userId", u.getUserId());
        m.put("username", u.getUsername());
        m.put("role", u.getRole());
        return m;
    }
}
