package com.example.authapp.service;

import com.example.authapp.dto.authDto.AuthRequest;
import com.example.authapp.dto.authDto.AuthResponse;
import com.example.authapp.dto.authDto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(AuthRequest request);
}

