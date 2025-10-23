package com.hcshin.ddd_architecture.global.dtos.req;

import jakarta.validation.constraints.NotBlank;

public record GlobalReqDtoString(
  @NotBlank(message = "Value must not be empty.") String value
) {}
