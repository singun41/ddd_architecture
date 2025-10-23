package com.hcshin.ddd_architecture.user.domain.enums;

import com.hcshin.ddd_architecture.global.utils.EnumUtils;
import com.hcshin.ddd_architecture.global.utils.NamedEnum;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum Gender implements NamedEnum {
  M("male", "남자"), F("female", "여자");

  private final String title;
  private final String titleKo;


  public static Gender ofName(String name) {
    return EnumUtils.ofName(Gender.class, name);
  }


  public static Gender ofExactName(String name) {
    return EnumUtils.ofExactName(Gender.class, name);
  }
}
