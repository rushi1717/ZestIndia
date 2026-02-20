package com.productapi.service;

import com.productapi.dto.AuthRequest;
import com.productapi.dto.AuthResponse;
import com.productapi.dto.RegisterRequest;

public interface AuthService {

    String register(RegisterRequest request);

    AuthResponse login(AuthRequest request);

    String verifyUser(String username);
}
