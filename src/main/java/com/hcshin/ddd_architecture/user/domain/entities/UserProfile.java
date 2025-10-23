package com.hcshin.ddd_architecture.user.domain.entities;

import java.util.UUID;

import com.hcshin.ddd_architecture.global.annotations.EntityKeyGenerator;
import com.hcshin.ddd_architecture.global.domain.entities.EntityUpdateTimestamp;
import com.hcshin.ddd_architecture.global.others.ColumnDefinitions;
import com.hcshin.ddd_architecture.user.domain.enums.Gender;
import com.hcshin.ddd_architecture.user.domain.vos.UserId;
import com.hcshin.ddd_architecture.user.domain.vos.ManagerProps;
import com.hcshin.ddd_architecture.user.domain.vos.Nickname;
import com.hcshin.ddd_architecture.user.domain.vos.UserEmail;
import com.hcshin.ddd_architecture.user.domain.vos.UserPw;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "t_user_profile")
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class UserProfile extends EntityUpdateTimestamp {   // 유저 정보 테이블. 1:1 관계
  @Id
  @Column(name = ColumnDefinitions.NAME_UUID, columnDefinition = ColumnDefinitions.BINARY_16, nullable = false, updatable = false)
  @EntityKeyGenerator
  private UUID uuid;

  @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.PERSIST)
  @JoinColumn(name = ColumnDefinitions.NAME_USER_UUID, columnDefinition = ColumnDefinitions.BINARY_16, nullable = false, updatable = false, unique = true)
  private AppUser user;

  @Embedded
  @AttributeOverride(name = "value", column = @Column(name = "c_nickname", length = 20, nullable = false, unique = true))
  private Nickname nickname;

  @Embedded
  @AttributeOverride(name = "value", column = @Column(name = "c_email", length = 100, unique = true))
  private UserEmail email;

  @Column(name = "c_birth_year")
  private Integer birthYear;

  @Column(name = "c_gender", columnDefinition = ColumnDefinitions.CHAR_1)
  @Enumerated(EnumType.STRING)
  private Gender gender;

  @Embedded
  @AttributeOverrides(value = {
    @AttributeOverride(name = "category", column = @Column(name = "c_category", columnDefinition = ColumnDefinitions.VARCHAR_20)),
    @AttributeOverride(name = "managerId", column = @Column(name = "c_manager_id", columnDefinition = ColumnDefinitions.VARCHAR_20)),
  })
  private ManagerProps managerProps;   // 매니저 전용 속성


  @Transient
  private UserMetadata metadata;


  private UserProfile(
    AppUser appUser,
    Nickname nickname, UserEmail email, Integer birthYear, Gender gender,
    ManagerProps managerProps
  ) {
    this.user = appUser;
    this.nickname = nickname;
    this.email = email;
    this.birthYear = birthYear;
    this.gender = gender;
    this.metadata = new UserMetadata(appUser);
  }


  public static UserProfile createUser(
    UserId id, UserPw pw, Nickname nickname,
    UserEmail email, Integer birthYear, Gender gender
  ) {
    AppUser appUser = AppUser.createUser(id, pw);
    return new UserProfile(appUser, nickname, email, birthYear, gender, null);
  }


  public static UserProfile createManager(
    UserId id, UserPw pw, Nickname nickname,
    UserEmail email, Integer birthYear, Gender gender,
    ManagerProps managerProps
  ) {
    AppUser appUser = AppUser.createManager(id, pw);
    return new UserProfile(appUser, nickname, email, birthYear, gender, managerProps);
  }


  public boolean isUnchangedNickname(Nickname nickname) {
    if(nickname == null) {
      throw new IllegalArgumentException("nickname cannot be null");
    }
    return this.nickname.equals(nickname);
  }


  public void changeNickname(Nickname nickname) {
    if(nickname == null) {
      throw new IllegalArgumentException("nickname cannot be null");
    }
    this.nickname = nickname;
  }


  public boolean isUnchangedEmail(UserEmail email) {
    if(email == null) {
      return true;  // 입력한 이메일이 null인 경우, 변경되지 않은 것으로 간주
    }

    if(this.email == null) {
      return false;  // 기존 이메일이 null인 경우, 변경된 것으로 간주
    }

    return this.email.equals(email);
  }


  public void changeEmail(UserEmail email) {
    if(email == null) {
      return;  // 이메일이 null인 경우, 기존 이메일을 유지
    }
    this.email = email;
  }


  public void changeBirthYear(Integer birthYear) {
    this.birthYear = birthYear;  // null 허용
  }


  public void changeGender(Gender gender) {
    this.gender = gender;  // null 허용
  }
}
