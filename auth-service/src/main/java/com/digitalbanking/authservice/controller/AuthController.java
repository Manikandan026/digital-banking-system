package com.digitalbanking.authservice.controller;

import com.digitalbanking.authservice.dto.AuthRequest;
import com.digitalbanking.authservice.dto.AuthResponse;
import com.digitalbanking.authservice.model.AppUser;
import com.digitalbanking.authservice.model.Role;
import com.digitalbanking.authservice.repository.UserRepository;
import com.digitalbanking.authservice.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;


    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest auth){
        if(userRepository.findByUsername(auth.getUsername()).isPresent()){
            return ResponseEntity.badRequest().body("User name already exist");
        }
        AppUser user = new AppUser();
        user.setUsername(auth.getUsername());
        user.setPassword(passwordEncoder.encode(auth.getPassword()));
        user.setRole(Role.USER);
        userRepository.save(user);
        return ResponseEntity.ok("User Resgistered");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest auth){
        try {
            var authToken = new UsernamePasswordAuthenticationToken(auth.getUsername(), auth.getPassword());
            authenticationManager.authenticate(authToken);
            String token = jwtUtil.generateToken(auth.getUsername());
            return ResponseEntity.ok(new AuthResponse(token));
        } catch (AuthenticationException ex){
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }
}
