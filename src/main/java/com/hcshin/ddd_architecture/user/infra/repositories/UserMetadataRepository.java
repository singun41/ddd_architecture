package com.hcshin.ddd_architecture.user.infra.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcshin.ddd_architecture.user.domain.entities.UserMetadata;

public interface UserMetadataRepository extends JpaRepository<UserMetadata, UUID> {
  Optional<UserMetadata> findByUserUuid(UUID userUuid);
}
