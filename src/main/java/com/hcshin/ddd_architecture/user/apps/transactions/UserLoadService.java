package com.hcshin.ddd_architecture.user.apps.transactions;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hcshin.ddd_architecture.user.domain.entities.AppUser;
import com.hcshin.ddd_architecture.user.domain.entities.UserMetadata;
import com.hcshin.ddd_architecture.user.domain.entities.UserProfile;
// import com.hcshin.ddd_architecture.user.domain.enums.SignUpType;
import com.hcshin.ddd_architecture.user.infra.repositories.AppUserRepository;
import com.hcshin.ddd_architecture.user.infra.repositories.UserMetadataRepository;
import com.hcshin.ddd_architecture.user.infra.repositories.UserProfileRepository;
import com.hcshin.ddd_architecture.user.infra.repositories.UserQuery;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserLoadService {
  private final AppUserRepository appUserRepository;
  private final UserProfileRepository userProfileRepository;
  private final UserMetadataRepository userMetadataRepository;
  private final UserQuery userQuery;


  public Optional<AppUser> findAppUser(UUID userUuid) {
    if(userUuid == null) {
      throw new IllegalArgumentException("유저의 고유ID가 입력되지 않았습니다.");
    }
    return appUserRepository.findById(userUuid);
  }


  public Optional<AppUser> findAppUser(String id) {
    if(StringUtils.isBlank(id)) {
      throw new IllegalArgumentException("아이디가 입력되지 않았습니다.");
    }
    return appUserRepository.findByUserIdValue(id);
  }


  // public Optional<AppUser> findAppUserByNative(String id) {
  //   if(StringUtils.isBlank(id)) {
  //     throw new IllegalArgumentException("아이디가 입력되지 않았습니다.");
  //   }
  //   return userQuery.findUserByType(id, SignUpType.NATIVE);
  // }


  // public Optional<AppUser> findAppUserByKakao(String id) {
  //   if(StringUtils.isBlank(id)) {
  //     throw new IllegalArgumentException("아이디가 입력되지 않았습니다.");
  //   }
  //   return userQuery.findUserByType(id, SignUpType.KAKAO);
  // }


  // public Optional<AppUser> findAppUserByApple(String id) {
  //   if(StringUtils.isBlank(id)) {
  //     throw new IllegalArgumentException("아이디가 입력되지 않았습니다.");
  //   }
  //   return userQuery.findUserByType(id, SignUpType.APPLE);
  // }


  public Optional<UserProfile> findUserProfile(UUID userUuid) {
    if(userUuid == null) {
      throw new IllegalArgumentException("유저의 고유ID가 입력되지 않았습니다.");
    }

    return userQuery.findUserProfile(userUuid);
  }


  public Optional<UserProfile> findUserProfileByUserId(String userId) {
    if(StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("아이디가 입력되지 않았습니다.");
    }
    return userProfileRepository.findByUserUserIdValue(userId);
  }


  public Optional<UserProfile> findUserProfileByNickname(String nickname) {
    if(StringUtils.isBlank(nickname)) {
      throw new IllegalArgumentException("닉네임이 입력되지 않았습니다.");
    }
    return userProfileRepository.findByNicknameValue(nickname);
  }


  public List<UserProfile> findAllUserProfileByEmail(String email) {
    if(StringUtils.isBlank(email)) {
      throw new IllegalArgumentException("유저 이메일이 입력되지 않았습니다.");
    }
    return userProfileRepository.findAllByEmailValue(email);
  }


  public Optional<UserMetadata> findUserMetadata(UUID userUuid) {
    if(userUuid == null) {
      throw new IllegalArgumentException("유저 고유ID가 입력되지 않았습니다.");
    }
    return userMetadataRepository.findByUserUuid(userUuid);
  }
}
