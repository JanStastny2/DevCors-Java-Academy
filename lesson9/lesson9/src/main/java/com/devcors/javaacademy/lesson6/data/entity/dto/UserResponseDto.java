package com.devcors.javaacademy.lesson6.data.entity.dto;

import com.devcors.javaacademy.lesson6.data.entity.enums.UserRole;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Builder
@Accessors(chain = true)
public class UserResponseDto {
    private Long id;
    private String email;
    private String firstname;
    private String lastname;
    private String address;
    private UserRole role;
}
