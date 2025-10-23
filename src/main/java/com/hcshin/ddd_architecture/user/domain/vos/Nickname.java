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
@Getter
@EqualsAndHashCode(of = "value")
public class Nickname {
  private String value;


  public Nickname(String value) {
    validate(value);
    this.value = value.trim();
  }


  public static void validate(String value) {
    if(StringUtils.isBlank(value) || value.length() > 20) {
      throw new CustomExCommonBizLogic("닉네임은 20자 이하로 작성해주세요.");
    }

    if(StringUtils.containsAnyIgnoreCase(value, LogicConstants.FORBIDDEN_SUBSTRINGS_ENG)) {
      throw new CustomExCommonBizLogic(LogicConstants.FORBIDDEN_SUBSTRINGS_ENG_GUIDE_MESSAGE);
    }

    if(StringUtils.containsAny(value, LogicConstants.FORBIDDEN_SUBSTRINGS_KOR)) {
      throw new CustomExCommonBizLogic(LogicConstants.FORBIDDEN_SUBSTRINGS_KOR_GUIDE_MESSAGE);
    }
  }
}
