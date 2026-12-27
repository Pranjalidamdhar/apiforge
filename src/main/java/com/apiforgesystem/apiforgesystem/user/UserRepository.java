package com.apiforgesystem.apiforgesystem.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    Page<User> findByRoleAndStatus(Role role, UserStatus status, Pageable pageable);

    @Query("""
    SELECT u FROM User u
    WHERE (:role IS NULL OR u.role = :role)
      AND (:status IS NULL OR u.status = :status)
""")
    Page<User> findFiltered(@Param("role") Role role,
                            @Param("status") UserStatus status,
                            Pageable pageable);
}
