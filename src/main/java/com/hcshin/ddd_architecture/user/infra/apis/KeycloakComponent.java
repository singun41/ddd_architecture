package com.hcshin.ddd_architecture.user.infra.apis;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleScopeResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.hcshin.ddd_architecture.global.envs.KeycloakEnv;
import com.hcshin.ddd_architecture.global.exceptions.customs.CustomExKeycloak;
import com.hcshin.ddd_architecture.user.infra.apis.data.KeycloakTokenData;
import com.hcshin.ddd_architecture.user.infra.apis.data.KeycloakUserData;

import jakarta.ws.rs.core.Response;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class KeycloakComponent {
  private final KeycloakEnv keycloakEnv;
  private final Keycloak keycloak;
  private final RestClient keycloakRestClient;


  /**
   * Keycloak에 유저 생성
   * <p> 유저 등록시 클라이언트의 role을 지정해서 생성할 수 없다.
   * <p> 그래서 먼저 유저의 기본정보를 등록하고 바로 이어서 유저의 role을 client의 role로 업데이트한다.
   * <p> client role은 키클락 서버에 미리 등록되어 있어야 한다.
   */
  public void createUser(String id, String pw) {
    if(StringUtils.isBlank(id)) {
      throw new CustomExKeycloak(CustomExKeycloak.ErrorCode.USER_ID_BLANK, "아이디가 입력되지 않았습니다.");
    }

    if(StringUtils.isBlank(pw)) {
      throw new CustomExKeycloak(CustomExKeycloak.ErrorCode.USER_PW_BLANK, "비밀번호가 입력되지 않았습니다.");
    }

    UserRepresentation user = new UserRepresentation();
    user.setUsername(id);
    user.setEnabled(true);

    CredentialRepresentation credential = new CredentialRepresentation();
    credential.setType(CredentialRepresentation.PASSWORD);
    credential.setValue(pw);
    credential.setTemporary(false); // 비밀번호가 임시 비밀번호가 아님을 명시
    user.setCredentials(List.of(credential));

    // 같은 username(user의 id)가 있는 경우 409, {"errorMessage":"User exists with same username"}
    // 성공할 경우 200 OK
    UsersResource usersResource = keycloak.realm(keycloakEnv.realm()).users();
    Response res = usersResource.create(user);

    if(HttpStatus.valueOf(res.getStatus()).isError()) {
      String errorMessage = res.readEntity(String.class);
      
      if(res.getStatus() == 409) {   // 유저가 이미 존재하는 경우
        throw new CustomExKeycloak(CustomExKeycloak.ErrorCode.USER_EXISTS, errorMessage);
      }
      throw new CustomExKeycloak(CustomExKeycloak.ErrorCode.CREATE_USER_FAILED, errorMessage);
    }
  }


  private KeycloakUserData getKeycloakUserData(String id) {
    UsersResource usersResource = keycloak.realm(keycloakEnv.realm()).users();
    List<UserRepresentation> userRepresentations = usersResource.search(id);

    if(CollectionUtils.isEmpty(userRepresentations)) {
      throw new CustomExKeycloak(CustomExKeycloak.ErrorCode.USER_NOT_FOUND, "유저 정보를 찾을 수 없습니다.");
    }

    // getFirst() 대신 get(0) 사용, getFirst()는 값이 없으면 NoSuchElementException 예외가 발생한다.
    UserRepresentation userRepresentation = userRepresentations.get(0);
    if(userRepresentation == null) {
      throw new CustomExKeycloak(CustomExKeycloak.ErrorCode.USER_NOT_FOUND, "유저 정보를 찾을 수 없습니다.");
    }

    UserResource userResource = usersResource.get(userRepresentation.getId());
    return new KeycloakUserData(userResource, userRepresentation);
  }


  public enum ClientRole {
    USER, MANAGER;
  }


  public enum ClientRoleUpdateType {
    ADD, REMOVE
  }


  public void addUserRole(String id, ClientRole role) {
    updateUserRole(id, role, ClientRoleUpdateType.ADD);
  }

  
  public void removeUserRole(String id, ClientRole role) {
    updateUserRole(id, role, ClientRoleUpdateType.REMOVE);
  }


  public void updateUserRole(String id, ClientRole role, ClientRoleUpdateType type) {
    KeycloakUserData userData = getKeycloakUserData(id);

    RealmResource realmResource = keycloak.realm(keycloakEnv.realm());
    UserResource userResource = userData.userResource();

    ClientRepresentation clientRepresentation = realmResource.clients().findAll().stream().filter(
      e -> e.getClientId().equals(keycloakEnv.client())
    ).findAny().orElseThrow(
      () -> new CustomExKeycloak(CustomExKeycloak.ErrorCode.CLIENT_NOT_FOUND, "클라이언트 정보를 찾을 수 없습니다.")
    );

    RolesResource rolesResource = realmResource.clients().get(clientRepresentation.getId()).roles();
    RoleScopeResource roleScopeResource = userResource.roles().clientLevel(clientRepresentation.getId());

    List<RoleRepresentation> targetRoles = new ArrayList<>();

    rolesResource.list().stream().filter(
      roleRepresentation -> roleRepresentation.getName().equals(role.name().toLowerCase())
    ).findAny().ifPresent(
      targetRoles::add
    );

    switch(type) {
      case ADD -> roleScopeResource.add(targetRoles);
      case REMOVE -> roleScopeResource.remove(targetRoles);
    }
  }


  public void updateUser(String id, String pw, boolean enabled) {
    KeycloakUserData userData = getKeycloakUserData(id);
    UserResource userResource = userData.userResource();
    UserRepresentation userRepresentation = userData.userRepresentation();

    // 비밀번호 변경
    if(StringUtils.isNotBlank(pw)) {
      CredentialRepresentation credential = new CredentialRepresentation();
      credential.setType(CredentialRepresentation.PASSWORD);
      credential.setValue(pw);
      credential.setTemporary(false); // 비밀번호가 임시 비밀번호가 아님을 명시
      userResource.resetPassword(credential);
    }

    // 활성화 상태 변경
    userRepresentation.setEnabled(enabled);
    userResource.update(userRepresentation);
  }


  public void addUserAttributes(String id, String key, String value) {
    KeycloakUserData userData = getKeycloakUserData(id);
    UserResource userResource = userData.userResource();
    UserRepresentation userRepresentation = userData.userRepresentation();

    // 유저의 attributes에 key-value 추가
    if(userRepresentation.getAttributes() == null) {
      userRepresentation.setAttributes(new java.util.HashMap<>());
    }
    
    userRepresentation.getAttributes().put(key, List.of(value));
    userResource.update(userRepresentation);
  }


  private String getOpenidConnectUrl() {
    return new StringBuilder()
      .append(keycloakEnv.serverUrl())
      .append("/realms/")
      .append(keycloakEnv.realm())
      .append("/protocol/openid-connect/token")
      .toString();
  }


  @AllArgsConstructor(access = AccessLevel.PRIVATE)
  @Getter
  private enum GrantType {
    PASSWORD("password"),
    REFRESH_TOKEN("refresh_token");

    private final String value;
  }


  private MultiValueMap<String, String> getCommonFormData(GrantType type) {
    MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
    formData.add("client_id", keycloakEnv.client());
    formData.add("client_secret", keycloakEnv.clientSecret());
    formData.add("grant_type", type.getValue());
    return formData;
  }


  public KeycloakTokenData getToken(String id, String pw) {
    MultiValueMap<String, String> formData = getCommonFormData(GrantType.PASSWORD);
    formData.add("username", id.toLowerCase());   // Keycloak에서 username은 소문자로 저장되므로 소문자로 변환해서 보내야 함
    formData.add("password", pw);

    return keycloakRestClient.post()
      .uri(getOpenidConnectUrl())
      .contentType(MediaType.APPLICATION_FORM_URLENCODED)
      .body(formData)
      .accept(MediaType.APPLICATION_JSON)
      .retrieve()
      .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
        String errorBody = "";
        try {
          errorBody = new String(res.getBody().readAllBytes());
          log.warn("Keycloak login failed. user id: {}, {}", id, errorBody);
        } catch (Exception e) {
          log.error("Keycloak login failed. user id: {}, failed to read error body.", id);
        }
        throw new CustomExKeycloak(
          CustomExKeycloak.ErrorCode.SIGN_IN_FAILED,
          "로그인에 실패했습니다. 아이디와 비밀번호를 확인해주세요."
        );
      })
      .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
        String errorBody = "";
        try {
          errorBody = new String(res.getBody().readAllBytes());
        } catch (Exception e) {
          errorBody = "Failed to read error response";
        }
        throw new CustomExKeycloak(CustomExKeycloak.ErrorCode.OTHER, errorBody);
      })
      .body(KeycloakTokenData.class);
  }


  public KeycloakTokenData refreshToken(String refreshToken) {
    MultiValueMap<String, String> formData = getCommonFormData(GrantType.REFRESH_TOKEN);
    formData.add("refresh_token", refreshToken);

    return keycloakRestClient.post()
      .uri(getOpenidConnectUrl())
      .contentType(MediaType.APPLICATION_FORM_URLENCODED)
      .body(formData)
      .accept(MediaType.APPLICATION_JSON)
      .retrieve()
      .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
        String errorBody = "";
        try {
          errorBody = new String(res.getBody().readAllBytes());
          log.warn("Keycloak token refresh failed. {}", errorBody);
        } catch (Exception e) {
          log.error("Keycloak token refresh failed. failed to read error body.");
        }
        throw new CustomExKeycloak(
          CustomExKeycloak.ErrorCode.REFRESH_TOKEN_FAILED,
          "로그인이 해제되었습니다. 다시 로그인해주세요."
        );
      })
      .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
        String errorBody = "";
        try {
          errorBody = new String(res.getBody().readAllBytes());
        } catch (Exception e) {
          errorBody = "Failed to read error response";
        }
        throw new CustomExKeycloak(
          CustomExKeycloak.ErrorCode.OTHER, errorBody
        );
      })
      .body(KeycloakTokenData.class);
  }


  public void deleteUser(String id) {
    KeycloakUserData userData = getKeycloakUserData(id);
    UserResource userResource = userData.userResource();
    userResource.remove();
    log.info("Keycloak user deleted. id: {}", id);
  }
}
