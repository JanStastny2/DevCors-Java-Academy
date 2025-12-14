package com.devcors.javaacademy.lesson6.data.mapper;

import com.devcors.javaacademy.lesson6.data.entity.User;
import com.devcors.javaacademy.lesson6.data.entity.dto.UserCreateDto;
import com.devcors.javaacademy.lesson6.data.entity.dto.UserResponseDto;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponseDto toResponseDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .address(user.getAddress())
                .role(user.getRole())
                .build();
    }

    public User toEntity(UserCreateDto dto) {
        return User.builder()
                .email(dto.getEmail())
                .firstname(dto.getFirstname())
                .lastname(dto.getLastname())
                .address(dto.getAddress())
                .role(dto.getRole())
                .password(dto.getPassword())
                .build();
    }

    public void updateEntityFromDto(UserCreateDto dto, User user) {
        user.setEmail(dto.getEmail());
        user.setFirstname(dto.getFirstname());
        user.setLastname(dto.getLastname());
        user.setAddress(dto.getAddress());
        user.setRole(dto.getRole());
        user.setPassword(dto.getPassword());
    }
}
