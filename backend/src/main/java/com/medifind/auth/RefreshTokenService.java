package com.medifind.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import com.medifind.security.JwtService;
import com.medifind.user.User;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RefreshTokenService {
    private final JwtService jwtService;

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;
    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }
    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Unable to hash refresh token",
                    exception
            );
        }
    }

    @Transactional
    public String createRefreshToken(User user) {

        String token = jwtService.generateRefreshToken(user.getEmail());

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(token));
        refreshToken.setExpiresAt(
                LocalDateTime.now().plusSeconds(
                        refreshTokenExpiration / 1000
                )
        );

        refreshTokenRepository.save(refreshToken);

        return token;
    }

    @Transactional(readOnly = true)
    public User validateRefreshToken(String token) {

        if (!jwtService.isRefreshToken(token)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        String tokenHash = hashToken(token);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Refresh token not found"
                ));

        if (refreshToken.isRevoked()
                || refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Refresh token is expired or revoked"
            );
        }

        User user = refreshToken.getUser();

        if (!user.isActive()) {
            throw new IllegalArgumentException("Account is inactive");
        }

        if (!jwtService.extractEmail(token).equals(user.getEmail())) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        return user;
    }
    @Transactional
    public void revokeRefreshToken(String token) {

        String tokenHash = hashToken(token);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Refresh token not found"
                ));

        refreshToken.setRevoked(true);

        refreshTokenRepository.save(refreshToken);
    }
    @Transactional
    public String rotateRefreshToken(String token) {

        // Validate the existing refresh token
        User user = validateRefreshToken(token);

        // Find and revoke the old token
        String tokenHash = hashToken(token);

        RefreshToken existingToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid refresh token"));

        existingToken.setRevoked(true);
        refreshTokenRepository.save(existingToken);

        // Generate and store a new refresh token
        return createRefreshToken(user);
    }
}