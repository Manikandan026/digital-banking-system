package com.digitalbanking.authservice.service;

import com.digitalbanking.authservice.model.AppUser;
import com.digitalbanking.authservice.repository.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService{


    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(()->new UsernameNotFoundException("User not found"+username));
        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(Collections.singleton(() -> "ROLE_" + user.getRole().name()))
                .build();
    }
}
