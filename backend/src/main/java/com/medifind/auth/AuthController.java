package com.medifind.auth;

import com.medifind.security.JwtService;
import com.medifind.user.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final RefreshTokenService refreshTokenService;
    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(
            AuthService authService,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {

        this.authService = authService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public String register(
            @Valid @RequestBody RegisterRequest request) {

        authService.register(request);

        return "Registration successful";
    }

    @PostMapping("/register/pharmacy-owner")
    @ResponseStatus(HttpStatus.CREATED)
    public String registerPharmacyOwner(
            @Valid @RequestBody RegisterRequest request) {

        authService.registerPharmacyOwner(request);

        return "Pharmacy owner registration successful";
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request) {

        User user = authService.authenticate(request);

        String accessToken =
                jwtService.generateAccessToken(user.getEmail());

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

         return new AuthResponse(
                accessToken,
                refreshToken,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
    @PostMapping("/refresh")
    public AuthResponse refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        // Rotate the refresh token
        String newRefreshToken = refreshTokenService
                .rotateRefreshToken(request.getRefreshToken());

        // Get the user associated with the new token
        User user = refreshTokenService
                .validateRefreshToken(newRefreshToken);

        // Generate a new access token
        String newAccessToken = jwtService
                .generateAccessToken(user.getEmail());

        return new AuthResponse(
                newAccessToken,
                newRefreshToken,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @Valid @RequestBody RefreshTokenRequest request) {

        refreshTokenService.revokeRefreshToken(
                request.getRefreshToken()
        );
    }
}