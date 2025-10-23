package com.hcshin.ddd_architecture.user.apps.schedulers;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.hcshin.ddd_architecture.user.apps.core.UserPresenceService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserDomainScheduler {
  private final UserPresenceService userPresenceService;


  @Scheduled(fixedDelay = 1000 * 60 * 15)
  public void persistUserActivities() {
    userPresenceService.persistUserActivities();
  }
}
