package com.devcors.javaacademy.lesson6.rest;

import com.devcors.javaacademy.lesson6.data.entity.User;
import com.devcors.javaacademy.lesson6.data.entity.dto.UserCreateDto;
import com.devcors.javaacademy.lesson6.data.entity.dto.UserResponseDto;
import com.devcors.javaacademy.lesson6.data.mapper.UserMapper;
import com.devcors.javaacademy.lesson6.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    private final UserMapper userMapper;

    @GetMapping()
    public ResponseEntity<List<UserResponseDto>> getUsers() {
        List<User> users = userService.findAll();
        List<UserResponseDto> responseDtos = users.stream()
                .map(userMapper::toResponseDto)
                .toList();
        return ResponseEntity.ok(responseDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable Long id) {
        User user = userService.findById(id);
        return ResponseEntity.ok(userMapper.toResponseDto(user));
    }

    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@RequestBody UserCreateDto userCreateDto) {
        User savedUser = userService.create(userMapper.toEntity(userCreateDto));
        return ResponseEntity.ok(userMapper.toResponseDto(savedUser));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id,
                                           @RequestBody UserCreateDto userUpdateDto) {
      User updatedUser = userService.update(id, userMapper.toEntity(userUpdateDto));
      return ResponseEntity.ok(userMapper.toResponseDto(updatedUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<User> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.ok().build();
    }
}
