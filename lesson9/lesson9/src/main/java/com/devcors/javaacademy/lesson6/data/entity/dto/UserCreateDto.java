package com.devcors.javaacademy.lesson6.data.entity.dto;

import com.devcors.javaacademy.lesson6.data.entity.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

@Builder
@Data
@Accessors(chain = true)
public class UserCreateDto {
    @NotBlank
    private String email;
    private String firstname;
    private String lastname;
    private String address;
    private UserRole role;
    @NotBlank
    private String password;
}