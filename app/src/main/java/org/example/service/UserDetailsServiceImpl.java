package org.example.service;
import org.example.repository.UserRepository;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.UUID;

import org.example.entities.UserInfo;
import org.example.model.UserInfoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.Objects;

@Component
@AllArgsConstructor
@Data
public class UserDetailsServiceImpl implements UserDetailsService {
    //what will come here is the implementation of the userdetails service which will be used to load the user by username and return the userdetails object which will be used by the spring security to authenticate the user
    //here i am going to take details of user 
    @Autowired
    private  UserRepository userRepository;

    @Autowired
    private  PasswordEncoder passwordEncoder;

    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

  
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {

        log.debug("Entering in loadUserByUsername Method...");
        UserInfo user = userRepository.findByUsername(username);
        if(user == null){
            log.error("Username not found: " + username);
            throw new UsernameNotFoundException("could not found user..!!");
        }
        log.info("User Authenticated Successfully..!!!");
        return new CustomUserDetails(user);
    }
     public UserInfo checkIfUserAlreadyExist(UserInfoDto userInfoDto){
        return userRepository.findByUsername(userInfoDto.getUsername());
    }

    public Boolean signupUser(UserInfoDto userInfoDto){
        validateUserAttributes(userInfoDto);
        userInfoDto.setPassword(passwordEncoder.encode(userInfoDto.getPassword()));
        if(Objects.nonNull(checkIfUserAlreadyExist(userInfoDto))){
            return false;
        }
        String userId = UUID.randomUUID().toString();
        userRepository.save(new UserInfo(userId, userInfoDto.getUsername(), userInfoDto.getPassword(), new HashSet<>()));
        // pushEventToQueue
        return true;
    }
    private void validateUserAttributes(UserInfoDto userInfoDto) {

    // Username validation
    if (userInfoDto.getUsername() == null ||
        userInfoDto.getUsername().isBlank()) {

        throw new IllegalArgumentException("Username cannot be empty");
    }

    // Password validation
    if (userInfoDto.getPassword() == null ||
        !userInfoDto.getPassword().matches(".*[^a-zA-Z0-9].*")) {

        throw new IllegalArgumentException(
            "Password must contain at least one special character"
        );
    }
}
    

    //depedecny injection been performed here for the repository now we need to find the user

}
