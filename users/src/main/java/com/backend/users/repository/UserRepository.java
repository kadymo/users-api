package com.backend.users.repository;

import com.backend.users.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    boolean existsUserByUsername(String name);

    boolean existsUserByLogin(String login);

    Optional<User> findById(String id);

    Optional<User> findUserByUsername(String name);

    Optional<User> findUserByLogin(String login);
}