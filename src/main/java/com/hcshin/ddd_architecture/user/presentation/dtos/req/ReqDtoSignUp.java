package com.hcshin.ddd_architecture.user.presentation.dtos.req;

import com.hcshin.ddd_architecture.global.others.LogicConstants;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ReqDtoSignUp(
  @NotBlank(message = "아이디를 입력하세요.")
  @Schema(example = "test")
  String id,
  
  @NotBlank(message = "비밀번호를 입력하세요.")
  @Pattern(
    regexp = LogicConstants.PATTERN_USER_PW,
    message = "비밀번호는 영문, 숫자, 특수문자를 포함한 8자 이상이어야 합니다."
  )
  @Schema(example = "test")
  String pw,
  
  @NotBlank(message = "롤을 입력하세요.")
  @Schema(example = "user or manager")
  String role,
  
  @NotBlank(message = "닉네임을 입력하세요.")
  @Schema(example = "test")
  String nickname,
  
  // 카카오 로그인이 추가되면서 네이티브 가입은 이메일 필수로 전환.
  @NotBlank(message = "이메일을 입력하세요.")
  @Pattern(
    regexp = LogicConstants.PATTERN_EMAIL,
    message = "올바른 이메일 양식으로 입력하세요."
  )
  @Schema(example = "null")
  String email,
  
  @Nullable
  @Schema(example = "null")
  Integer birthYear, // 선택사항
  
  @Nullable
  @Schema(example = "null")
  String gender, // 선택사항

  @Nullable
  @Schema(example = "null")
  ReqDtoManagerProps managerProps
) {}
