package com.hcshin.ddd_architecture.user.domain.models;

import org.apache.commons.lang3.StringUtils;

import com.hcshin.ddd_architecture.global.domain.enums.UserRole;
import com.hcshin.ddd_architecture.user.domain.enums.Gender;
import com.hcshin.ddd_architecture.user.domain.vos.ManagerProps;
import com.hcshin.ddd_architecture.user.domain.vos.Nickname;
import com.hcshin.ddd_architecture.user.domain.vos.UserEmail;

import lombok.Builder;
import lombok.Getter;

@Getter
public class ProfileModel {
  private final Nickname nickname;
  private final UserEmail email;
  private final Integer birthYear;
  private final Gender gender;
  private final UserRole role;
  private final ManagerProps managerProps;


  @Builder
  private ProfileModel(
    String nickname, String email, Integer birthYear, String gender,
    String category, String managerId
  ) {
    this.nickname = new Nickname(nickname);

    if(StringUtils.isBlank(email)) {
      this.email = null;
    } else {
      this.email = new UserEmail(email);
    }

    this.birthYear = birthYear;

    if(StringUtils.isBlank(gender)) {
      this.gender = null;
    } else {
      this.gender = Gender.ofExactName(gender);
    }

    this.role = null; // role은 가입할 때만 설정되며, 프로필 수정에서는 사용하지 않음

    this.managerProps = (StringUtils.isBlank(category) && StringUtils.isBlank(managerId))
      ? null
      : ManagerProps.builder()
          .category(category)
          .managerId(managerId)
          .build();
  }


  // 프로필 조회시 사용되는 생성자, role 포함
  public ProfileModel(
    Nickname nickname, UserEmail email,
    Integer birthYear, Gender gender,
    UserRole role,
    ManagerProps managerProps
  ) {
    this.nickname = nickname;
    this.email = email;
    this.birthYear = birthYear;
    this.gender = gender;
    this.role = role;
    this.managerProps = managerProps;
  }


  public String getMaskEmail() {
    if(this.email == null || StringUtils.isBlank(this.email.getValue())) {
      return null;
    }

    String emailValue = this.email.getValue();
    int atIndex = emailValue.indexOf("@");
    if(atIndex <= 2) {
      return emailValue; // 이메일 형식이 올바르지 않은 경우, 마스킹하지 않고 그대로 반환
    }

    String localPart = emailValue.substring(0, atIndex);
    String domainPart = emailValue.substring(atIndex);

    String maskedLocalPart;
    if(localPart.length() <= 3) {
      // 3글자 이하면 처음 2글자만 표시
      maskedLocalPart = localPart.substring(0, Math.min(2, localPart.length())) + "*".repeat(Math.max(0, localPart.length() - 2));
    
    } else {
      // 4글자 이상이면 처음 2글자 + 중간 마스킹 + 마지막 1글자
      maskedLocalPart = localPart.substring(0, 2) + "*".repeat(localPart.length() - 3) + localPart.charAt(localPart.length() - 1);
    }

    return maskedLocalPart + domainPart;
  }
}
