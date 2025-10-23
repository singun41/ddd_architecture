package com.hcshin.ddd_architecture.user.apps.core;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hcshin.ddd_architecture.global.apps.GlobalUserContextService;
import com.hcshin.ddd_architecture.user.apps.transactions.UserLoadService;
import com.hcshin.ddd_architecture.user.domain.entities.AppUser;
import com.hcshin.ddd_architecture.user.domain.entities.UserProfile;

import lombok.RequiredArgsConstructor;

/**
 * <p> GlobalUserContextService 와 동일한 성격의 클래스.
 * <p> User 도메인에서는 LoggedInUser 엔티티를 사용하지 않고
 * <p> AppUser 엔티티를 사용하므로 AppUser 엔티티를 로컬쓰레드에서 가져오는 용도이다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserContextService {
  private final UserLoadService userLoadService;
  private final GlobalUserContextService globalUserContextService;


  public UUID getUserUuid() {
    return globalUserContextService.getUserUuid();
  }


  public AppUser getUser() {
    return userLoadService.findAppUser(getUserUuid()).orElseThrow(
      () -> new IllegalStateException("Logged in user(AppUser) not found.")
    );
  }


  public UserProfile getProfile() {
    return userLoadService.findUserProfile(getUserUuid()).orElseThrow(
      () -> new IllegalStateException("Logged in user profile not found.")
    );
  }
}
