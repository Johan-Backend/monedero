package com.johan.monedero.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.johan.monedero.user.UserService;

@Service 
public class AuthService{
    private final UserService userService;
    private final PasswordEncoder encoder;

    public AuthService(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.encoder = passwordEncoder;
    }

    public void signUp(String email, String password){
        userService.createUser(email, encoder.encode(password));
    }
} 