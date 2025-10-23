package com.hcshin.ddd_architecture.user.apps.core;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hcshin.ddd_architecture.global.events.data.UserActivityEvent;
import com.hcshin.ddd_architecture.user.apps.transactions.UserLoadService;
import com.hcshin.ddd_architecture.user.domain.entities.UserMetadata;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserPresenceService {
  private final Map<UUID, UserActivityEvent> userActivityCache = new ConcurrentHashMap<>();
  private final UserLoadService userLoadService;


  public void updateUserActivity(UserActivityEvent event) {
    userActivityCache.put(event.getUserUuid(), event);
  }

  /**
   * 유저의 활동 정보를 영속화한다.
   * UserDomainScheduler에서 주기적으로 호출된다.
   * 서버가 종료되기 직전에 반드시 호출되도록 하려고 했으나
   * 서버가 종료되면서 트랜잭션 매니저를 먼저 정리할 수 있기 때문에 정확히 보장할 수 없다.
   * 크리티컬한 부분이 아니므로 종료시 업데이트는 우선 보류한다.
  */
  @Transactional
  public void persistUserActivities() {
    if(userActivityCache.isEmpty()) {
      return;
    }
    
    userActivityCache.forEach((userUuid, event) -> {
      Optional<UserMetadata> metadata = userLoadService.findUserMetadata(userUuid);
      metadata.ifPresent(entity -> {
        entity.updateLastAccessed(
          event.getMethod(),
          event.getEndpoint(), 
          event.getIp(),
          event.getUserAgent()
        );
      });
    });
    
    userActivityCache.clear();
  }
}
