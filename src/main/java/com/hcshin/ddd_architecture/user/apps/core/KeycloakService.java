package com.hcshin.ddd_architecture.user.apps.core;

import org.springframework.stereotype.Service;

import com.hcshin.ddd_architecture.global.domain.enums.UserRole;
import com.hcshin.ddd_architecture.user.domain.vos.UserId;
import com.hcshin.ddd_architecture.user.domain.entities.UserProfile;
import com.hcshin.ddd_architecture.user.domain.models.UserTokenModel;
import com.hcshin.ddd_architecture.user.domain.vos.UserPw;
import com.hcshin.ddd_architecture.user.infra.apis.KeycloakComponent;
import com.hcshin.ddd_architecture.user.infra.apis.data.KeycloakTokenData;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KeycloakService {
  private final KeycloakComponent keycloakComponent;


  public void createUser(UserId id, UserPw pw, UserRole role) {
    keycloakComponent.createUser(id.getValue(), pw.getValue());

    switch(role) {
      case USER -> keycloakComponent.addUserRole(id.getValue(), KeycloakComponent.ClientRole.USER);
      case MANAGER -> keycloakComponent.addUserRole(id.getValue(), KeycloakComponent.ClientRole.MANAGER);
      default -> {}
    }
  }


  public void addUserAttributes(UserProfile profile) {
    String id = profile.getUser().getUserId().getLowerCase();   // 키클락에 저장된 username이다.
    keycloakComponent.addUserAttributes(id, "user-id", profile.getUser().getUuid().toString());
    keycloakComponent.addUserAttributes(id, "nickname", profile.getNickname().getValue());
  }


  public UserTokenModel signIn(String id, String pw) {
    KeycloakTokenData data = keycloakComponent.getToken(id, pw);

    return new UserTokenModel(
      data.accessToken(),
      data.expiresIn(),
      data.refreshExpiresIn(),
      data.refreshToken(),
      data.tokenType()
    );
  }


  public UserTokenModel refreshToken(String refreshToken) {
    KeycloakTokenData data = keycloakComponent.refreshToken(refreshToken);

    return new UserTokenModel(
      data.accessToken(),
      data.expiresIn(),
      data.refreshExpiresIn(),
      data.refreshToken(),
      data.tokenType()
    );
  }


  public void changePassword(UserId id, UserPw rawPassword) {
    keycloakComponent.updateUser(id.getValue(), rawPassword.getValue(), true);
  }


  public void disableUser(UserId id) {
    keycloakComponent.updateUser(id.getValue(), null, false);
  }


  public void changeNickname(UserId id, String nickname) {
    keycloakComponent.addUserAttributes(id.getValue(), "nickname", nickname);
  }


  public void deleteUser(UserId id) {
    keycloakComponent.deleteUser(id.getValue());
  }
}
