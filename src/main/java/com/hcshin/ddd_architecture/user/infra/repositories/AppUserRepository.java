package com.hcshin.ddd_architecture.user.infra.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcshin.ddd_architecture.user.domain.entities.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
  Optional<AppUser> findByUserIdValue(String id);
  Optional<AppUser> findByUserIdValueAndEnabledIsTrue(String id);
}
