package com.example.customersupportticketing.controller;

import com.example.customersupportticketing.dto.AuthResponse;
import com.example.customersupportticketing.dto.LoginRequest;
import com.example.customersupportticketing.dto.RegisterRequest;
import com.example.customersupportticketing.entity.User;
import com.example.customersupportticketing.security.JwtUtil;
import com.example.customersupportticketing.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request,
                                      @RequestParam(defaultValue = "false") boolean agent) {

        User user = userService.registerUser(request.getUsername(), request.getPassword(), agent);
        return ResponseEntity.ok("User registered with id: " + user.getId());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(), request.getPassword()
                )
        );

        UserDetails principal = (UserDetails) authentication.getPrincipal();

        String token = jwtUtil.generateToken(principal.getUsername(), new HashMap<>());

        return ResponseEntity.ok(new AuthResponse(token));
    }
}


