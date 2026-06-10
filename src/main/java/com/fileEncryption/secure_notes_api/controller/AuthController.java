package com.fileEncryption.secure_notes_api.controller;

import org.springframework.web.bind.annotation.*;

import com.fileEncryption.secure_notes_api.entity.User;
import com.fileEncryption.secure_notes_api.service.UserService;
import com.fileEncryption.secure_notes_api.util.JwtUtil;

@RestController
@RequestMapping("/auth")

public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    // REGISTER
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.register(user);
    }

    // LOGIN
    @PostMapping("/login")
    public String login(@RequestBody User user) {
        boolean success = userService.login(
                user.getUsername(),
                user.getPassword()
        );

        if (success) {
            String token = jwtUtil.generateToken(user.getUsername());
            return token;
        }

        return "Hatalı giriş";
    }
}