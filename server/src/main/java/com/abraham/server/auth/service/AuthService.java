package com.abraham.server.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.abraham.server.auth.dto.AuthResponse;
import com.abraham.server.auth.dto.LoginRequest;
import com.abraham.server.auth.dto.RegisterRequest;
import com.abraham.server.security.jwt.JwtService;
import com.abraham.server.security.model.CustomUserDetails;
import com.abraham.server.security.service.CustomUserDetailsService;
import com.abraham.server.user.entity.Role;
import com.abraham.server.user.entity.User;
import com.abraham.server.user.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService customUserDetailsService;

    @Transactional
    public AuthResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new IllegalArgumentException("User already exists with email : " + request.email());
        } 
            
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setBio(request.bio());
        user.setLocation(request.location());
        user.setGithubUrl(request.githubUrl());
        user.setProfession(request.profession());
        user.setLinkedinUrl(request.linkedinUrl());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);

        User savedUser = userRepository.save(user);
        
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(savedUser.getEmail());
        String token = jwtService.generateToken(userDetails);
        
        return new AuthResponse(
            savedUser.getId(),
            token,
            savedUser.getName(), 
            savedUser.getEmail()
        );
    }

    public AuthResponse login(LoginRequest request){
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.email(),
                request.password()
            )
        );

        CustomUserDetails userDetails = (CustomUserDetails)
            customUserDetailsService.loadUserByUsername(request.email());

        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
            userDetails.getId(),
            token,
            userDetails.getName(),
            userDetails.getUsername()
        );
    }
}
