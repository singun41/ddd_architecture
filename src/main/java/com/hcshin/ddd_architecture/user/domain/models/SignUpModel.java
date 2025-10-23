package com.hcshin.ddd_architecture.user.domain.models;

import org.apache.commons.lang3.StringUtils;

import com.hcshin.ddd_architecture.global.domain.enums.UserRole;
import com.hcshin.ddd_architecture.user.domain.vos.UserId;
import com.hcshin.ddd_architecture.user.domain.enums.Gender;
import com.hcshin.ddd_architecture.user.domain.vos.ManagerProps;
import com.hcshin.ddd_architecture.user.domain.vos.Nickname;
import com.hcshin.ddd_architecture.user.domain.vos.UserEmail;
import com.hcshin.ddd_architecture.user.domain.vos.UserPw;

import lombok.Builder;
import lombok.Getter;

@Getter
public class SignUpModel {
  private final UserId id;
  private final UserPw pw;
  private final UserRole role;
  private final Nickname nickname;
  private final UserEmail email;
  private final Integer birthYear;
  private final Gender gender;
  private final ManagerProps managerProps;


  @Builder
  private SignUpModel(
    String id, String pw,String role,
    String nickname, String email, Integer birthYear, String gender,
    String category, String managerId
  ) {
    this.id = UserId.fromNative(id);
    this.pw = new UserPw(pw);
    this.role = UserRole.ofName(role);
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

    this.managerProps = (StringUtils.isBlank(category) && StringUtils.isBlank(managerId))
      ? null
      : ManagerProps.builder()
          .category(category)
          .managerId(managerId)
          .build();
  }


  public SignUpModel(
    UserId id, UserPw pw,UserRole role,
    Nickname nickname, UserEmail email, Integer birthYear, Gender gender,
    ManagerProps managerProps
  ) {
    this.id = id;
    this.pw = pw;
    this.role = role;
    this.nickname = nickname;
    this.email = email;
    this.birthYear = birthYear;
    this.gender = gender;
    this.managerProps = managerProps;
  }
}
