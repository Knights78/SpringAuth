package org.example.auth;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserConfig
{

    @Bean//beans is created mesna 
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    

}