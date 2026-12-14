package com.example.authz.repository;

import com.example.authz.entity.User;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    @Cacheable(value = "userPermissions", key = "#username + ':' + #permission")
    // The Magic Query: Checks the live database in real-time!
    @Query("SELECT COUNT(p) > 0 FROM User u " +
            "JOIN u.roles r JOIN r.permissions p " +
            "WHERE u.username = :username AND p.code = :permission")
    boolean hasPermission(@Param("username") String username, @Param("permission") String permission);

}