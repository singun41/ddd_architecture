package com.hcshin.ddd_architecture.user.infra.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.hcshin.ddd_architecture.user.domain.entities.QUserProfile;
import com.hcshin.ddd_architecture.user.domain.entities.UserProfile;
import com.querydsl.jpa.impl.JPAQueryFactory;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UserQuery {
  private final JPAQueryFactory queryFactory;


  public Optional<UserProfile> findUserProfile(UUID userUuid) {
    QUserProfile userProfile = QUserProfile.userProfile;

    return Optional.ofNullable(
      queryFactory
      .selectFrom(userProfile)
      .join(userProfile.user)
      .fetchJoin()
      .where(userProfile.user.uuid.eq(userUuid))
      .fetchOne()
    );
  }
}
