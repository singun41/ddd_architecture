package com.hcshin.ddd_architecture.global.infra;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcshin.ddd_architecture.global.domain.entities.LoggedInUser;

public interface LoggedInUserRepository extends JpaRepository<LoggedInUser, UUID> {
  
}
