package com.hcshin.ddd_architecture.global.exceptions.customs;

import lombok.Getter;

@Getter
public class CustomExKeycloak extends RuntimeException {
  public enum ErrorCode {
    USER_ID_BLANK,        // 유저 아이디가 비어있음
    USER_PW_BLANK,        // 유저 비밀번호가 비어있음
    CREATE_USER_FAILED,   // 유저 생성 실패
    USER_EXISTS,          // 유저 이미 존재
    USER_NOT_FOUND,       // 유저 없음
    CLIENT_NOT_FOUND,     // 클라이언트 없음
    SIGN_IN_FAILED,       // 로그인 실패
    REFRESH_TOKEN_FAILED, // 토큰 갱신 실패
    OTHER,                // 기타 에러
  }

  private final ErrorCode errorCode;

  public CustomExKeycloak(ErrorCode errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
  }
}
