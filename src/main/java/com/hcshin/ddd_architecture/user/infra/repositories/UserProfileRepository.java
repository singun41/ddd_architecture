package com.hcshin.ddd_architecture.user.infra.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.JpaRepository;

import com.hcshin.ddd_architecture.user.domain.entities.AppUser;
import com.hcshin.ddd_architecture.user.domain.entities.UserProfile;

public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
  @EntityGraph(attributePaths = {"user"}, type = EntityGraphType.FETCH)
  Optional<UserProfile> findByUser(AppUser appUser);

  // 쿼리메서드가 테이블 중복 JOIN된 JPQL을 만들어서 QueryDSL로 변경함.
  // @EntityGraph(attributePaths = {"user"}, type = EntityGraphType.FETCH)
  // Optional<UserProfile> findByUserUuid(UUID userUuid);

  @EntityGraph(attributePaths = {"user"}, type = EntityGraphType.FETCH)
  Optional<UserProfile> findByUserUserIdValue(String id);

  @EntityGraph(attributePaths = {"user"}, type = EntityGraphType.FETCH)
  Optional<UserProfile> findByNicknameValue(String nickname);

  @EntityGraph(attributePaths = {"user"}, type = EntityGraphType.FETCH)
  List<UserProfile> findAllByEmailValue(String email);
}
