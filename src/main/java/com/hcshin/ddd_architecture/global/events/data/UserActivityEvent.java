package com.hcshin.ddd_architecture.global.events.data;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Getter
@EqualsAndHashCode(of = "userUuid")
public class UserActivityEvent{
  private UUID userUuid;
  private String method;
  private String endpoint;
  private String ip;
  private String userAgent;
  private LocalDateTime accessTime;
}
