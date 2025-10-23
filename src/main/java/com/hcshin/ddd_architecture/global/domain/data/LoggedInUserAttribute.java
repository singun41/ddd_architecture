package com.hcshin.ddd_architecture.global.domain.data;

import java.util.UUID;

import com.hcshin.ddd_architecture.global.domain.enums.UserRole;

public record LoggedInUserAttribute(
  UUID uuid,
  String nickname,
  UserRole role
) {}
