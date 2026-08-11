package org.example.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.example.repository.RefreshTokenRepository;
import org.example.repository.UserRepository;
import org.example.entities.RefreshToken;
import org.example.entities.UserInfo;
import java.util.Optional;

@Service
public class RefreshTokenService {
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;//the injection has been done now

    @Autowired
    private UserRepository userRepository;

    ///we need to create the refresh token and save it inside th e table 
   public RefreshToken createRefreshToken(String username) {

                UserInfo userInfo = userRepository
                        .findByUsername(username);
                    if(userInfo == null){
                        throw new RuntimeException("User not found with username: " + username);
                    }

                RefreshToken refreshToken = RefreshToken.builder()
                        .userInfo(userInfo)
                        .token(java.util.UUID.randomUUID().toString())
                        .expiryDate(java.time.Instant.now().plusSeconds(60 * 60 * 24 * 7))
                        .build();

                return refreshTokenRepository.save(refreshToken);
        }
        public Optional<RefreshToken> findByToken(String token) {
            return refreshTokenRepository.findByToken(token);
        }

        public RefreshToken verifyExpiration(RefreshToken token) {
            if (token.getExpiryDate().isBefore(java.time.Instant.now())) {//getting red mark veacuse of hr lambon runtime get expiry is not defined instead norargs and alla rgs constructor is defined
                refreshTokenRepository.delete(token);
                throw new RuntimeException("Refresh token has expired. Please login again.");
            }
            return token;
        }
        
        

}

