package com.example.auth.repository;

import com.example.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    @Query("SELECT DISTINCT p.code FROM User u " +
           "JOIN u.roles r JOIN r.permissions p " +
           "WHERE u.username = :username")
    List<String> findPermissionCodesByUsername(@Param("username") String username);

    @Query("SELECT DISTINCT r.name FROM User u JOIN u.roles r WHERE u.username = :username")
    List<String> findRoleNamesByUsername(@Param("username") String username);
}
