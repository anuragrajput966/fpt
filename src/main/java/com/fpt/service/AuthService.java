package com.fpt.service;

import com.fpt.payload.AuthResponse;
import com.fpt.payload.LoginRequest;

public interface AuthService {
    AuthResponse login(LoginRequest request);
}