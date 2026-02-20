package com.productapi.service;

import com.productapi.dto.*;
import com.productapi.entity.*;
import com.productapi.exception.UsernameAlreadyExistsException;
import com.productapi.repository.UserRepository;
import com.productapi.utils.JwtUtil;
import com.productapi.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthServiceImpl authService;

    // ================= REGISTER SUCCESS =================

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = new RegisterRequest();
        request.setUsername("john");
        request.setPassword("password");

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("password"))
                .thenReturn("encoded-password");

        String result = authService.register(request);

        assertEquals("User registered successfully", result);
        verify(userRepository).save(any(com.productapi.entity.User.class));
    }

    // ================= REGISTER FAIL =================

    @Test
    void shouldThrowExceptionIfUsernameExists() {

        RegisterRequest request = new RegisterRequest();
        request.setUsername("john");

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(new com.productapi.entity.User()));

        assertThrows(UsernameAlreadyExistsException.class,
                () -> authService.register(request));

        verify(userRepository, never()).save(any());
    }

    // ================= LOGIN SUCCESS =================

    @Test
    void shouldLoginSuccessfully() {

        AuthRequest request = new AuthRequest();
        request.setUsername("john");
        request.setPassword("password");

        UserDetails userDetails = User.builder()
                .username("john")
                .password("encoded")
                .roles("USER")
                .build();

        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(authentication.getPrincipal())
                .thenReturn(userDetails);

        when(jwtUtil.generateAccessToken(userDetails))
                .thenReturn("access-token");

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("refresh-token");

        when(refreshTokenService.createRefreshToken("john"))
                .thenReturn(refreshToken);

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
    }

    // ================= VERIFY =================

    @Test
    void shouldVerifyUser() {

        String result = authService.verifyUser("john");

        assertEquals("Logged in as: john", result);
    }
}