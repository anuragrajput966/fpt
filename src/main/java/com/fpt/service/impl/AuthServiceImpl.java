package com.fpt.service.impl;

import com.fpt.entity.User;
import com.fpt.payload.AuthResponse;
import com.fpt.payload.LoginRequest;
import com.fpt.repository.UserRepository;
import com.fpt.security.JwtUtil; // Assuming you put JwtUtil in a security package
import com.fpt.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse login(LoginRequest request) {
        // This will automatically check the plain text password and verify if isEnabled() is true
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(); 

        String jwtToken = jwtUtil.generateToken(user);

        return AuthResponse.builder()
                .token(jwtToken)
                .userName(user.getUsername())
                .build();
    }
}