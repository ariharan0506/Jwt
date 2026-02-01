package com.example.authapp.service;

import com.example.authapp.config.JwtService;
import com.example.authapp.dto.authDto.AuthRequest;
import com.example.authapp.dto.authDto.AuthResponse;
import com.example.authapp.dto.authDto.RegisterRequest;
import com.example.authapp.model.User;
import com.example.authapp.repository.UserRepository;
import com.example.authapp.utils.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.BadCredentialsException;

import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadCredentialsException("Email already in use");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(List.of(Constants.ROLE_USER))
                .active(true)
                .build();

        userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), user);

        return new AuthResponse(token, user.getUsername(),user.getId(), user.getRoles());
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getEmail(), user);
        return new AuthResponse(token, user.getUsername(), user.getId(),user.getRoles());
    }
}
