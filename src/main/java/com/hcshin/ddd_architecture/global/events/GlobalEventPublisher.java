package com.hcshin.ddd_architecture.global.events;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.hcshin.ddd_architecture.global.events.data.UserActivityEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GlobalEventPublisher {
  private final ApplicationEventPublisher publisher;


  public void userActivity(UserActivityEvent event) {
    publisher.publishEvent(event);
  }
}
