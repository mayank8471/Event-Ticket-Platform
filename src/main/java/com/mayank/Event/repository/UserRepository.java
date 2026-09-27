package com.mayank.Event.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mayank.Event.Entity.User;

public interface UserRepository extends  JpaRepository<User, UUID>{

}
