package com.hcshin.ddd_architecture.user.apps.events;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.hcshin.ddd_architecture.user.apps.events.data.NicknameEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserEventPublisher {
  private final ApplicationEventPublisher publisher;


  // UserEventListener 에서 수신.
  public void publishNicknameEvent(NicknameEvent event) {
    publisher.publishEvent(event);
  }
}
