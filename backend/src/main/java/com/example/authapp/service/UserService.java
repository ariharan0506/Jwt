package com.example.authapp.service;

import com.example.authapp.dto.authDto.UserDto;
import com.example.authapp.model.User;
import com.example.authapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;


    public UserDto getProfile(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getRoles());
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserDto(u.getId(), u.getUsername(), u.getEmail(), u.getRoles()))
                .collect(Collectors.toList());
    }
}

