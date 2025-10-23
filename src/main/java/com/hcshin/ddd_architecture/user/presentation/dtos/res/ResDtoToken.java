package com.hcshin.ddd_architecture.user.presentation.dtos.res;

public record ResDtoToken(
  String accessToken,
  long expiresIn,
  long refreshExpiresIn,
  String refreshToken,
  String tokenType
) {}
