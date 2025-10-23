package com.hcshin.ddd_architecture.user.domain.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class UserTokenModel {
  private final String accessToken;
  private final long expiresIn;
  private final long refreshExpiresIn;
  private final String refreshToken;
  private final String tokenType;
}
