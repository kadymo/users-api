package com.backend.users.repository;

import com.backend.users.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsUserByName(String name);

    boolean existsUserByLogin(String login);

    Optional<User> findById(UUID id);

    Optional<User> findUserByName(String name);

    Optional<User> findUserByLogin(String login);
}