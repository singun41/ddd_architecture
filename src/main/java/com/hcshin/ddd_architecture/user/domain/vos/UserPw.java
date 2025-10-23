package com.hcshin.ddd_architecture.user.domain.vos;

import org.apache.commons.lang3.StringUtils;

import com.hcshin.ddd_architecture.global.exceptions.customs.CustomExCommonBizLogic;
import com.hcshin.ddd_architecture.global.others.LogicConstants;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "value")
@Getter
public class UserPw {
  private String value;


  public UserPw(String value) {
    validate(value);
    this.value = value;
  }


  public boolean isEncrypted() {   // $2a$는 BCrypt 암호화된 문자열의 접두사
    return StringUtils.startsWith(this.value, "$2a$");
  }


  public boolean isPlaintext() {   // 평문 비밀번호는 암호화되지 않은 상태
    return !isEncrypted();
  }


  public static void validate(String value) {
    if(!value.matches(LogicConstants.PATTERN_USER_PW)) {
      throw new CustomExCommonBizLogic("비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하여 8자 이상이어야 합니다.");
    }
  }
}
