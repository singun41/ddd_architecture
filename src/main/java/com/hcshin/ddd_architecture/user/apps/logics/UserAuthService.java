package com.hcshin.ddd_architecture.user.apps.logics;

import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hcshin.ddd_architecture.global.exceptions.customs.CustomExCommonBizLogic;
import com.hcshin.ddd_architecture.user.apps.core.KeycloakService;
import com.hcshin.ddd_architecture.user.apps.core.PasswordResetComponent;
import com.hcshin.ddd_architecture.user.apps.core.PwEncryptionComponent;
import com.hcshin.ddd_architecture.user.apps.core.UserContextService;
import com.hcshin.ddd_architecture.user.apps.transactions.UserLoadService;
import com.hcshin.ddd_architecture.user.apps.transactions.UserPersistService;
import com.hcshin.ddd_architecture.user.domain.entities.AppUser;
import com.hcshin.ddd_architecture.user.domain.entities.UserProfile;
import com.hcshin.ddd_architecture.user.domain.models.SignUpModel;
import com.hcshin.ddd_architecture.user.domain.models.UserTokenModel;
import com.hcshin.ddd_architecture.user.domain.vos.Nickname;
import com.hcshin.ddd_architecture.user.domain.vos.UserEmail;
import com.hcshin.ddd_architecture.user.domain.vos.UserId;
import com.hcshin.ddd_architecture.user.domain.vos.UserPw;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserAuthService {
  private final KeycloakService keycloakService;
  private final UserContextService userContextService;
  private final PwEncryptionComponent pwEncryptionComponent;
  private final PasswordResetComponent passwordResetComponent;

  private final UserProfileService userProfileService;
  private final UserPersistService userPersistService;
  private final UserLoadService userLoadService;


  private void checkExistUserId(UserId userId) {
    userLoadService.findAppUser(userId.getValue()).ifPresent(user -> {
      throw new CustomExCommonBizLogic("이미 사용중인 아이디입니다.");
    });
  }


  // 사용 가능한 아이디 체크할 때는 사용중지된 계정까지 모두 체크
  public boolean isUserIdAvailable(String userId) {
    try {
      String trimmedId = userId.trim();
      UserId.validate(trimmedId);
      return userLoadService.findAppUser(trimmedId).isEmpty();

    } catch(Exception e) {
      return false;
    }
  }


  /**
   * <p> 유저 생성 메소드.
   * <p> 아이디, 닉네임, 이메일은 유니크해야 하며, 중복 시 예외 발생.
   * <p> 이메일은 선택사항임. 없을 시 체크하지 않음.
   * <p> 키클락을 먼저 생성하게 되면 서비스 로직에서 예외가 발생했을 때 키클락이 롤백되지 않음.
   * <p> 따라서, 키클락 유저 생성은 엔티티 저장 후 진행함.
   * @param model 회원가입 모델
   */
  private UserProfile createUser(SignUpModel model) {
    UserProfile profile = userPersistService.createUser(model);
    keycloakService.createUser(model.getId(), model.getPw(), model.getRole());
    keycloakService.addUserAttributes(profile);

    return profile;
  }


  @Transactional
  public void signUp(SignUpModel model) {
    if(model == null) {
      throw new IllegalArgumentException("model cannot be null");
    }

    UserId userId = model.getId();
    checkExistUserId(userId);

    Nickname nickname = model.getNickname();
    userProfileService.checkExistNickname(nickname);

    createUser(model);
  }


  public UserTokenModel signIn(String id, String pw) {
    Optional<AppUser> user = userLoadService.findAppUser(id);
    if(user.isPresent()) {
      return keycloakService.signIn(id, pw);
    }
    throw new CustomExCommonBizLogic("아이디 또는 비밀번호가 올바르지 않습니다.");
  }


  public UserTokenModel refreshToken(String refreshToken) {
    if(StringUtils.isBlank(refreshToken)) {
      throw new IllegalArgumentException("refreshToken cannot be null or blank");
    }
    return keycloakService.refreshToken(refreshToken);
  }


  @Transactional
  public void changePassword(String current, String newer) {
    if(StringUtils.isBlank(newer)) {
      throw new CustomExCommonBizLogic("새 패스워드를 입력해 주세요.");
    }

    AppUser user = userContextService.getUser();

    // 1. 현재 패스워드가 입력한 현재 패스워드와 일치하는지 체크
    if(pwEncryptionComponent.isNotEquals(user, current)) {
      throw new CustomExCommonBizLogic("현재 패스워드가 일치하지 않습니다.");
    }

    // 2. 새 패스워드가 현재 패스워드와 동일한지 체크
    if(pwEncryptionComponent.isEquals(user, newer)) {
      throw new CustomExCommonBizLogic("새 패스워드가 현재 패스워드와 동일합니다.");
    }

    // 3. 새 패스워드를 암호화해서 저장.
    user.changePassword(new UserPw(newer));
    keycloakService.changePassword(user.getUserId(), user.getUserPw());
  }


  @Transactional
  public void resetPassword(String id, UserEmail email) {
    List<UserProfile> profiles = userLoadService.findAllUserProfileByEmail(email.getValue());
    
    profiles.stream().filter(
      profile -> profile.getUser().isMatchId(id)
    ).findAny().ifPresentOrElse(
      profile -> {
        AppUser user = profile.getUser();
        boolean matched = user.getUserId().getValue().equals(id);

        if(matched) {
          passwordResetComponent.reset(user, email);
          keycloakService.changePassword(user.getUserId(), user.getUserPw());
        
        } else {
          throw new CustomExCommonBizLogic("해당 아이디와 이메일로 가입된 계정이 없습니다.");
        }

      }, () -> {
        throw new CustomExCommonBizLogic("해당 아이디와 이메일로 가입된 계정이 없습니다.");
      }
    );
  }


  @Transactional
  public void unsubscribe() {
    UserProfile profile = userContextService.getProfile();
    AppUser user = profile.getUser();
    
    keycloakService.deleteUser(user.getUserId());
    userPersistService.deleteUser(profile);
  }
}
