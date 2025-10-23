package com.hcshin.ddd_architecture.user.presentation.dtos.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;

public record ReqDtoProfile(
  @NotBlank(message = "닉네임을 입력하세요.")
  @Schema(example = "test")
  String nickname,
  
  @Nullable
  @Schema(example = "test@abc.com")
  String email,

  @Nullable
  @Schema(example = "1990")
  Integer birthYear,

  @Nullable
  @Schema(example = "M or F")
  String gender,

  @Nullable
  @Schema(example = "null")
  String category,

  @Nullable
  @Schema(example = "null")
  String managerId
) {}
