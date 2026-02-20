package com.productapi.service;

import com.productapi.dto.AuthResponse;
import com.productapi.dto.RefreshTokenRequest;
import com.productapi.entity.RefreshToken;

public interface RefreshTokenService {

    RefreshToken createRefreshToken(String username);

    RefreshToken verifyExpiration(RefreshToken token);

    AuthResponse refreshAccessToken(RefreshTokenRequest request);
}
