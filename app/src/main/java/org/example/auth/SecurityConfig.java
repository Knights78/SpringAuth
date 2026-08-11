package org.example.auth;

import org.example.service.UserDetailsServiceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.Data;

@Configuration
@EnableMethodSecurity
@Data
public class SecurityConfig {

    // Spring injects the PasswordEncoder bean here
    @Autowired
    private final PasswordEncoder passwordEncoder;

    // Spring injects our custom UserDetailsService here
    @Autowired
    private final UserDetailsServiceImpl userDetailsServiceImpl;


    // Creates the PasswordEncoder bean used for encoding/checking passwords
    


    // Configures which APIs are public/protected and the security filter chain
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthFilter jwtAuthFilter) throws Exception {

        return http

                // Disable CSRF and CORS
                .csrf(AbstractHttpConfigurer::disable)
                .cors(CorsConfigurer::disable)

                // Define which endpoints need authentication
                .authorizeHttpRequests(auth -> auth

                        // These APIs are public
                        .requestMatchers(
                                "/auth/v1/login",
                                "/auth/v1/refreshToken",
                                "/auth/v1/signup"
                        ).permitAll()

                        // Every other API requires authentication
                        .anyRequest().authenticated()
                )

                // JWT application is stateless
                .sessionManagement(sess ->
                        sess.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Enable HTTP Basic authentication
                .httpBasic(Customizer.withDefaults())

                // Run JWT filter before username/password filter
                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                // Use our authentication provider
                .authenticationProvider(authenticationProvider())

                // Build the security filter chain
                .build();
    }


    // Configures how username/password authentication happens
    @Bean
    public AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider authenticationProvider =
                new DaoAuthenticationProvider();

        // Tell provider how to find the user
        authenticationProvider.setUserDetailsService(
                userDetailsServiceImpl
        );

        // Tell provider how to check the password
        authenticationProvider.setPasswordEncoder(
                passwordEncoder
        );

        return authenticationProvider;
    }


    // Provides AuthenticationManager for login authentication
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {

        return config.getAuthenticationManager();
    }
}