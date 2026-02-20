package com.productapi.service.impl;

import com.productapi.dto.AuthResponse;
import com.productapi.dto.RefreshTokenRequest;
import com.productapi.entity.RefreshToken;
import com.productapi.entity.User;
import com.productapi.exception.ResourceNotFoundException;
import com.productapi.repository.RefreshTokenRepository;
import com.productapi.repository.UserRepository;
import com.productapi.service.RefreshTokenService;
import com.productapi.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;


    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenDuration;

    @Override
    @Transactional
    public RefreshToken createRefreshToken(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 🔥 Delete existing refresh token if present
        refreshTokenRepository.findByUser(user)
                .ifPresent(refreshTokenRepository::delete);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(
                LocalDateTime.now().plusSeconds(refreshTokenDuration / 1000)
        );
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyExpiration(RefreshToken token) {

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token expired");
        }
        return token;
    }

    @Override
    public AuthResponse refreshAccessToken(RefreshTokenRequest request) {

        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() ->
                        new RuntimeException("Invalid refresh token"));

        verifyExpiration(refreshToken);

        User user = refreshToken.getUser();

        String newAccessToken =
                jwtUtil.generateAccessToken(
                        new org.springframework.security.core.userdetails.User(
                                user.getUsername(),
                                "",
                                List.of(new SimpleGrantedAuthority(
                                        user.getRole().name()))
                        )
                );

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .build();
    }
}
