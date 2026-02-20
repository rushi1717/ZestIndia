package com.productapi.controller;


import com.productapi.dto.*;
import com.productapi.service.AuthService;
import com.productapi.service.RefreshTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthController authController;

    // -------------------- REGISTER --------------------

    @Test
    void shouldRegisterUser() {

        RegisterRequest request = new RegisterRequest();
        request.setUsername("test@example.com");
        request.setPassword("password");

        when(authService.register(request))
                .thenReturn("User registered successfully");

        ResponseEntity<String> response =
                authController.register(request);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("User registered successfully", response.getBody());
        verify(authService).register(request);
    }

    // -------------------- LOGIN --------------------

    @Test
    void shouldLoginUser() {

        AuthRequest request = new AuthRequest();
        request.setUsername("test@example.com");
        request.setPassword("password");

        AuthResponse authResponse = new AuthResponse();
        authResponse.setAccessToken("access-token");
        authResponse.setRefreshToken("refresh-token");

        when(authService.login(request))
                .thenReturn(authResponse);

        ResponseEntity<AuthResponse> response =
                authController.login(request);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("access-token", response.getBody().getAccessToken());
        verify(authService).login(request);
    }

    // -------------------- VERIFY --------------------

    @Test
    void shouldVerifyUser() {

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("test@example.com");

        when(authService.verifyUser("test@example.com"))
                .thenReturn("User verified");

        ResponseEntity<String> response =
                authController.verify(authentication);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("User verified", response.getBody());
        verify(authService).verifyUser("test@example.com");
    }

    // -------------------- REFRESH TOKEN --------------------

    @Test
    void shouldRefreshToken() {

        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("refresh-token");

        AuthResponse responseDTO = new AuthResponse();
        responseDTO.setAccessToken("new-access-token");
        responseDTO.setRefreshToken("refresh-token");

        when(refreshTokenService.refreshAccessToken(request))
                .thenReturn(responseDTO);

        ResponseEntity<AuthResponse> response =
                authController.refreshToken(request);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("new-access-token", response.getBody().getAccessToken());
        verify(refreshTokenService).refreshAccessToken(request);
    }
}
