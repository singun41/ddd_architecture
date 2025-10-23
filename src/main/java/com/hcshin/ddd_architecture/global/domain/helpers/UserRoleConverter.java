package com.hcshin.ddd_architecture.global.domain.helpers;

import com.hcshin.ddd_architecture.global.domain.enums.UserRole;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/*
 * 실제 애플리케이션에서는 필요에 따라 더 많은 역할을 정의할 수 있다.
 * 그리고 그에 따라 DB에 저장되는 값이 단순히 lowercase 문자열이 아닐 수도 있다.
 */
@Converter
public class UserRoleConverter implements AttributeConverter<UserRole, String> {
  // UserRole enum을 DB에 저장할 때 사용하는 값으로 변환하는 Converter
  // 예: USER -> "user", MANAGER -> "manager"
  @Override
  public String convertToDatabaseColumn(UserRole userRole) {
    return userRole != null ? userRole.getValue() : null;
  }

  // DB에서 읽어올 때 UserRole enum으로 변환
  @Override
  public UserRole convertToEntityAttribute(String dbData) {
    return dbData != null ? UserRole.fromValue(dbData) : null;
  }
}
