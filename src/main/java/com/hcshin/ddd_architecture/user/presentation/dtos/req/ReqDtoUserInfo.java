package com.hcshin.ddd_architecture.user.presentation.dtos.req;

import com.hcshin.ddd_architecture.global.others.LogicConstants;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ReqDtoUserInfo(
  @NotBlank(message = "아이디를 입력하세요.")
  String id,

  @NotBlank(message = "이메일을 입력하세요.")
  @Pattern(
    regexp = LogicConstants.PATTERN_EMAIL,
    message = "올바른 이메일 양식으로 입력하세요."
  )
  String email
) {}
