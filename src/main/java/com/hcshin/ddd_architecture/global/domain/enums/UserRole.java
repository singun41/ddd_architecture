package com.hcshin.ddd_architecture.global.domain.enums;

import com.hcshin.ddd_architecture.global.utils.EnumUtils;
import com.hcshin.ddd_architecture.global.utils.NamedEnum;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum UserRole implements NamedEnum {
  USER("user", "일반 유저"),
  MANAGER("manager", "매니저"),
  ADMIN("admin", "시스템 관리자");

  private final String value;   // DB에 저장할 때 사용하는 값.
  private final String title;


  public static UserRole fromValue(String value) {
    if (value == null) {
      throw new IllegalArgumentException("User role value cannot be null");
    }

    for (UserRole role : UserRole.values()) {
      if (role.getValue().equalsIgnoreCase(value)) {
        return role;
      }
    }
    throw new IllegalArgumentException("Invalid user role value: " + value);
  }


  public static UserRole ofName(String name) {
    return EnumUtils.ofName(UserRole.class, name);
  }


  public static UserRole ofExactName(String name) {
    return EnumUtils.ofExactName(UserRole.class, name);
  }


  public boolean isUser() {
    return this == USER;
  }


  public boolean isManager() {
    return this == MANAGER;
  }
}
