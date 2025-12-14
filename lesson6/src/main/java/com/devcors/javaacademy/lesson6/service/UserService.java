package com.devcors.javaacademy.lesson6.service;

import com.devcors.javaacademy.lesson6.data.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    Optional<User> findById(long id);

    List<User> findAll();
}
