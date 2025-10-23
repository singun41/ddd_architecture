package com.hcshin.ddd_architecture.user.infra.apis.params;

public record EmailSendParameter(
  String email,
  String title,
  String content
) {}
