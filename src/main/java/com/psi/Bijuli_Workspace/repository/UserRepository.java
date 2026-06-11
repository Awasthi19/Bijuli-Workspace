package com.psi.Bijuli_Workspace.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.psi.Bijuli_Workspace.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    @Query(value = "SELECT username, password, title, photo, branch_id " +
            "FROM tenant1.users WHERE username = :username " +
            "UNION ALL " +
            "SELECT username, password, title, photo, branch_id " +
            "FROM tenant2.users WHERE username = :username " +
            "UNION ALL " +
            "SELECT username, password, title, photo, branch_id " +
            "FROM tenant3.users WHERE username = :username " +
            "UNION ALL " +
            "SELECT username, password, title, photo, branch_id " +
            "FROM tenant4.users WHERE username = :username " +
            "UNION ALL " +
            "SELECT username, password, title, photo, branch_id " +
            "FROM test.users WHERE username = :username " +
            "LIMIT 1", nativeQuery = true)
    Optional<Object[]> findByUsernameAcrossAllTenants(@Param("username") String username);

}
