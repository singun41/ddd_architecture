package com.hcshin.ddd_architecture.global.others;

public interface LogicConstants {
  String JWT = "JWT";
  String BEARER = "bearer";

  String HYPHEN = "-";
  String COMMA = ",";
  String SPACE = " ";
  String BLANK = "";

  String LOG_ID = "LOG_ID";

  String USER_AGENT = "User-Agent";

  String UNKNOWN = "unknown";

  // 영문 대소문자, 숫자, 언더바(_), 하이픈(-), 마침표(.)만 사용가능한 3~30자의 아이디 패턴.
  String PATTERN_USER_ID = "^[a-zA-Z0-9_.-]{4,30}$";

  // 영문 대소문자, 숫자, 특수문자 포함 8자 이상 비밀번호 패턴.
  String PATTERN_USER_PW = "^(?=.*[a-zA-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$";

  // 이메일 패턴(특수문자가 허용됨)
  String PATTERN_EMAIL = "[\\w_\\-\\.]+@\\w+\\.\\w+(\\.\\w+)?{1,100}";

  String[] FORBIDDEN_SUBSTRINGS_ENG = {"admin", "system"};
  String[] FORBIDDEN_SUBSTRINGS_KOR = {"어드민", "시스템관리자"};

  String FORBIDDEN_SUBSTRINGS_ENG_GUIDE_MESSAGE = "'admin', 'system' 이 포함된 문자열은 사용할 수 없습니다.";
  String FORBIDDEN_SUBSTRINGS_KOR_GUIDE_MESSAGE = "'어드민', '시스템관리자' 가 포함된 문자열은 사용할 수 없습니다.";
}
