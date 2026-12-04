package com.ritik.job.repository;

import com.ritik.job.domain.UserStatus;
import com.ritik.job.modal.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  User findByEmail(String email);

  boolean existsByEmail(String email);

  @Query("Select u from User u where u.status = :status")
  List<User> findByStatusActive(@Param("status") UserStatus status);
}
