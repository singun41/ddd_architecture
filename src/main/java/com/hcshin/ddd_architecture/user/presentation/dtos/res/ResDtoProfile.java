package com.hcshin.ddd_architecture.user.presentation.dtos.res;

public record ResDtoProfile(
  String nickname,
  String email,
  Integer birthYear,
  String gender,
  String role,
  String category,
  String managerId
) {}
