package com.devcors.javaacademy.lesson6.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface CommonRepository<ENTITY, ID> extends JpaRepository<ENTITY, ID> {

}
