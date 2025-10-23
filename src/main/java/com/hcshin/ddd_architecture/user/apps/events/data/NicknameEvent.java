package com.hcshin.ddd_architecture.user.apps.events.data;

import com.hcshin.ddd_architecture.user.domain.vos.UserId;

public record NicknameEvent(
  UserId id,
  String value
) {}
