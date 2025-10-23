package com.hcshin.ddd_architecture.user.domain.entities;

import java.util.UUID;

import com.hcshin.ddd_architecture.global.annotations.EntityKeyGenerator;
import com.hcshin.ddd_architecture.global.domain.entities.EntityDefaultTimestamp;
import com.hcshin.ddd_architecture.global.domain.enums.UserRole;
import com.hcshin.ddd_architecture.global.domain.helpers.UserRoleConverter;
import com.hcshin.ddd_architecture.global.others.ColumnDefinitions;
import com.hcshin.ddd_architecture.user.apps.core.PwEncryptionComponent;
import com.hcshin.ddd_architecture.user.domain.vos.UserId;
import com.hcshin.ddd_architecture.user.domain.vos.UserPw;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@EntityListeners(PwEncryptionComponent.class)   // 비밀번호 암호화 컴포넌트
@Table(name = "t_user")
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@ToString(exclude = "userPw")   // 비밀번호는 제외
public class AppUser extends EntityDefaultTimestamp {   // 유저 메인 테이블.
  @Id
  @Column(name = ColumnDefinitions.NAME_UUID, columnDefinition = ColumnDefinitions.BINARY_16, nullable = false, updatable = false)
  @EntityKeyGenerator
  private UUID uuid;

  @Embedded
  @AttributeOverride(name = "value", column = @Column(name = "c_id", length = 20, nullable = false, updatable = false, unique = true))
  private UserId userId;   // id라고 쓰면 JPA 쿼리메서드의 findById()와 충돌하므로 userId로 선언.

  @Embedded
  @AttributeOverride(name = "value", column = @Column(name = "c_pw", length = 100, nullable = false))
  private UserPw userPw;

  @Column(name = "c_role", columnDefinition = ColumnDefinitions.VARCHAR_20, nullable = false, updatable = false)
  @Convert(converter = UserRoleConverter.class)
  private UserRole role;

  @Column(name = "c_is_enabled", nullable = false)
  private boolean enabled;


  private AppUser(UserId id, UserPw pw, UserRole role) {
    this.userId = id;
    this.userPw = pw;
    this.role = role;
    this.enabled = true;  // 기본적으로 활성화된 상태로 생성
  }


  public static AppUser createUser(UserId id, UserPw pw) {
    return new AppUser(id, pw, UserRole.USER);
  }


  public static AppUser createManager(UserId id, UserPw pw) {
    return new AppUser(id, pw, UserRole.MANAGER);
  }


  @PrePersist
  @PreUpdate
  protected void validations() {
    if(this.userId == null || this.userPw == null || this.role == null) {
      throw new IllegalArgumentException("유저 아이디, 비밀번호, 롤은 필수 입력값입니다.");
    }
  }


  public void changePassword(UserPw newPassword) {
    if(newPassword == null) {
      throw new IllegalArgumentException("new password cannot be null");
    }
    this.userPw = newPassword;
  }


  /**
   * 엔티티 리스너로 등록한 PwEncryptionComponent에서 호출함.
   * 다른 곳에서 호출하면 안 되기 때문에 암호화 여부를 체크해야 한다.
   */
  public void setEncryptedPassword(UserPw userPw) {
    if(userPw.isPlaintext()) {
      throw new IllegalArgumentException("비밀번호는 암호화된 값이어야 합니다.");
    }
    this.userPw = userPw;
  }


  public boolean isMatchId(String id) {
    if(this.userId == null || id == null) {
      return false;
    }
    return this.userId.getValue().equals(id);
  }


  public boolean isMatchId(UserId id) {
    if(this.userId == null || id == null) {
      return false;
    }
    return this.userId.getValue().equals(id.getValue());
  }
}
