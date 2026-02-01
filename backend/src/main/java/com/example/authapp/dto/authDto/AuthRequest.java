package com.example.authapp.dto.authDto;

import lombok.Data;

@Data
public class AuthRequest {

    private String email;
    private String password;
}

