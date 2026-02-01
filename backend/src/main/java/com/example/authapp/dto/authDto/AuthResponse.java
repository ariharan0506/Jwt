package com.example.authapp.dto.authDto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String username;
    private String userId;
    private List<String> roles;
}
