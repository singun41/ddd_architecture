package com.hcshin.ddd_architecture.user.presentation.dtos.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ReqDtoPassword(
  @NotBlank(message = "현재 비밀번호를 입력하세요.")
  @Schema(example = "test")
  String current,
  
  @NotBlank(message = "새 비밀번호를 입력하세요.")
  @Schema(example = "test")
  String newer
) {}
