package com.abraham.server.security.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.abraham.server.security.dto.SecurityUserDto;
import com.abraham.server.security.model.CustomUserDetails;
import com.abraham.server.user.entity.User;
import com.abraham.server.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found with email : " + username));
            
        return new CustomUserDetails(
            new SecurityUserDto(
                user.getId(), 
                user.getEmail(), 
                user.getPassword(),
                user.getRole())
            ,
            user.getName()
        );
    }
}
