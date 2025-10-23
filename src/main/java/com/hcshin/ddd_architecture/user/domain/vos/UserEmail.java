package com.hcshin.ddd_architecture.user.domain.vos;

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
public class UserEmail {
  private String value;


  public UserEmail(String value) {
    if(!value.matches(LogicConstants.PATTERN_EMAIL)) {
      throw new CustomExCommonBizLogic("유효하지 않은 이메일 형식입니다.");
    }

    this.value = value;
  }
}
