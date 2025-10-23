package com.hcshin.ddd_architecture.user.apps.core;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.hcshin.ddd_architecture.user.domain.entities.AppUser;
import com.hcshin.ddd_architecture.user.domain.vos.UserPw;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/*
 * AppUser 엔티티에 엔티티 리스너로 등록됨.
 * 엔티티가 저장될 때 비밀번호를 암호화.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PwEncryptionComponent {
  private final PasswordEncoder passwordEncoder;


  @PrePersist
  @PreUpdate
  public void encrypt(AppUser user) {
    log.info("Encrypting password for user: {}", user);
    if(user.getUserPw() != null && user.getUserPw().isPlaintext()) {
      // BCrypt로 암호화되지 않은 경우에만 암호화
      user.setEncryptedPassword(new UserPw(passwordEncoder.encode(user.getUserPw().getValue())));
    }
  }


  public boolean isEquals(AppUser user, String rawPassword) {
    if(user.getUserPw() == null || user.getUserPw().isPlaintext()) {
      return false; // 암호화되지 않은 비밀번호는 비교할 수 없음
    }
    
    return passwordEncoder.matches(rawPassword, user.getUserPw().getValue());
  }

  
  public boolean isNotEquals(AppUser user, String rawPassword) {
    return !isEquals(user, rawPassword);
  }
}
