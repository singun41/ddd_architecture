package com.hcshin.ddd_architecture.user.apps.logics;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hcshin.ddd_architecture.global.exceptions.customs.CustomExCommonBizLogic;
import com.hcshin.ddd_architecture.user.apps.core.UserContextService;
import com.hcshin.ddd_architecture.user.apps.events.UserEventPublisher;
import com.hcshin.ddd_architecture.user.apps.events.data.NicknameEvent;
import com.hcshin.ddd_architecture.user.apps.transactions.UserLoadService;
import com.hcshin.ddd_architecture.user.domain.entities.UserProfile;
import com.hcshin.ddd_architecture.user.domain.models.ProfileModel;
import com.hcshin.ddd_architecture.user.domain.vos.Nickname;
import com.hcshin.ddd_architecture.user.domain.vos.UserEmail;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserProfileService {
  private final UserContextService userContextService;
  private final UserLoadService userLoadService;
  private final UserEventPublisher eventPublisher;


  public ProfileModel get() {
    UserProfile profile = userContextService.getProfile();
    return new ProfileModel(
      profile.getNickname(),
      profile.getEmail(),
      profile.getBirthYear(),
      profile.getGender(),
      profile.getUser().getRole(), // 프로필 조회시 role도 포함
      profile.getManagerProps()
    );
  }


  @Transactional
  public void update(ProfileModel model) {
    UserProfile profile = userContextService.getProfile();

    changeNickname(profile, model.getNickname());
    changeEmail(profile, model.getEmail());

    profile.changeBirthYear(model.getBirthYear());
    profile.changeGender(model.getGender());
    

    eventPublisher.publishNicknameEvent(
      new NicknameEvent(profile.getUser().getUserId(), profile.getNickname().getValue())
    );
  }


  // UserAuthService에서도 사용
  public void checkExistNickname(Nickname nickname) {
    userLoadService.findUserProfileByNickname(nickname.getValue()).ifPresent(user -> {
      throw new CustomExCommonBizLogic("이미 사용중인 닉네임입니다.");
    });
  }


  private void changeNickname(UserProfile profile, Nickname nickname) {
    if(profile.isUnchangedNickname(nickname)) {
      return; // 닉네임이 변경되지 않은 경우 그대로 종료.
    }

    checkExistNickname(nickname);
    profile.changeNickname(nickname);
  }


  private void changeEmail(UserProfile profile, UserEmail email) {
    if(email == null || StringUtils.isBlank(email.getValue())) {
      return; // 이메일이 선택사항이므로 null일 그대로 종료.
    }

    if(profile.isUnchangedEmail(email)) {
      return; // 이메일이 변경되지 않은 경우 그대로 종료.
    }

    profile.changeEmail(email);
  }


  public boolean isNicknameAvailable(String nickname) {
    try {
      Nickname.validate(nickname);
      return userLoadService.findUserProfileByNickname(nickname).isEmpty();

    } catch(Exception e) {
      return false;
    }
  }
}
