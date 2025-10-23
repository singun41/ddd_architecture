package com.hcshin.ddd_architecture.user.domain.vos;

import org.apache.commons.lang3.StringUtils;

import com.hcshin.ddd_architecture.global.exceptions.customs.CustomExCommonBizLogic;
import com.hcshin.ddd_architecture.global.others.LogicConstants;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@EqualsAndHashCode(of = "value")
@ToString(of = "value")
public class UserId {
  private String value;


  private UserId(String value) {
    this.value = value.toLowerCase();   // 키클락은 아이디를 소문자로 저장하므로, 여기서도 소문자로 변환하여 저장.
  }


  public static UserId fromNative(String value) { // 유저가 입력한 아이디이므로 검증 필요.
    validate(value);
    return new UserId(value.trim());
  }


  public String getLowerCase() {
    return value.toLowerCase();
  }


  public static void validate(String value) {
    if(StringUtils.isBlank(value) || (value.length() > 30 && value.length() < 4)) {
      throw new CustomExCommonBizLogic("아이디는 4~30자 사이의 공백이 없는 문자열이어야 합니다.");
    }

    if(!value.matches(LogicConstants.PATTERN_USER_ID)) {
      throw new CustomExCommonBizLogic("아이디는 영문 대소문자, 숫자, 언더스코어(_), 하이픈(-), 마침표(.)만 허용됩니다.");
    }

    if(StringUtils.containsAnyIgnoreCase(value, LogicConstants.FORBIDDEN_SUBSTRINGS_ENG)) {
      throw new CustomExCommonBizLogic(LogicConstants.FORBIDDEN_SUBSTRINGS_ENG_GUIDE_MESSAGE);
    }
  }
}
