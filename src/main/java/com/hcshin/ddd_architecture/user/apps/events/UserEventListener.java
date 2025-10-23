package com.hcshin.ddd_architecture.user.apps.events;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.hcshin.ddd_architecture.global.events.data.UserActivityEvent;
import com.hcshin.ddd_architecture.user.apps.core.KeycloakService;
import com.hcshin.ddd_architecture.user.apps.core.UserPresenceService;
import com.hcshin.ddd_architecture.user.apps.events.data.NicknameEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 유저 도메인에서 필요한 모든 이벤트를 이 클래스가 모두 수신한다.
 * 이렇게 하면 어떤 이벤트를 수신해서 어디에서 처리하는지 한 눈에 볼 수 있다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventListener {
  private final UserPresenceService userPresenceService;
  private final KeycloakService keycloakService;


  @EventListener
  public void handleUserActivityEvent(UserActivityEvent event) {
    userPresenceService.updateUserActivity(event);
  }


  @EventListener
  public void handleNicknameEvent(NicknameEvent event) {
    log.info("Received NicknameEvent. {}", event);
    keycloakService.changeNickname(event.id(), event.value());
  }
}
