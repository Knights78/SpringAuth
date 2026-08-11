package org.example.controller;

import org.example.request.AuthRequest;
import org.example.request.RefreshTokenRequest;
import org.example.response.JwtResponse;
import org.example.entities.RefreshToken;
import org.example.entities.UserInfo;
import org.example.service.JwtService;
import org.example.service.RefreshTokenService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class TokenController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private AuthenticationManager authenticationManager;


    // LOGIN
    @PostMapping("auth/v1/login")
    public ResponseEntity<?> AuthenticateAndGetToken(
            @RequestBody AuthRequest authRequest) {

        // 1. Authenticate username and password
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                authRequest.getUsername(),
                                authRequest.getPassword()
                        )
                );

        // 2. If authentication is successful
        if (authentication.isAuthenticated()) {

            // 3. Create refresh token
            RefreshToken refreshToken =
                    refreshTokenService.createRefreshToken(
                            authRequest.getUsername()
                    );

            // 4. Create access token
            String accessToken =
                    jwtService.generateToken(
                            authRequest.getUsername()
                    );

            // 5. Return both tokens
            return new ResponseEntity<>(
                    JwtResponse.builder()
                            .accessToken(accessToken)
                            .refreshToken(refreshToken.getToken())
                            .build(),
                    HttpStatus.OK
            );

        } else {

            return new ResponseEntity<>(
                    "Authentication failed",
                    HttpStatus.UNAUTHORIZED
            );
        }
    }


    // REFRESH TOKEN
    @PostMapping("auth/v1/refreshToken")
    public ResponseEntity<?> refreshToken(
            @RequestBody RefreshTokenRequest request) {

        // 1. Get refresh token from request
        String requestToken = request.getRefreshToken();

        // 2. Find refresh token in database
        Optional<RefreshToken> refreshToken =
                refreshTokenService.findByToken(requestToken);

        // 3. Check whether refresh token exists
        if (refreshToken.isEmpty()) {
            return new ResponseEntity<>(
                    "Refresh Token is not in DB",
                    HttpStatus.NOT_FOUND
            );
        }

        // 4. Get actual RefreshToken object from Optional
        RefreshToken token = refreshToken.get();

        // 5. Check whether refresh token has expired
        refreshTokenService.verifyExpiration(token);

        // 6. Get the user associated with refresh token
        UserInfo userInfo = token.getUserInfo();

        // 7. Generate NEW access token
        String accessToken =
                jwtService.generateToken(
                        userInfo.getUsername()
                );

        // 8. Return new access token + existing refresh token
        return new ResponseEntity<>(
                JwtResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(token.getToken())
                        .build(),
                HttpStatus.OK
        );
    }
}