package com.hcshin.ddd_architecture.global.security;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.hcshin.ddd_architecture.global.domain.enums.UserRole;
import com.hcshin.ddd_architecture.user.domain.vos.Nickname;

import lombok.Getter;

@Getter
public class CustomAuthToken extends JwtAuthenticationToken {
  private final String userUuid;
  private final Nickname nickname;
  private final UserRole userRole;


  public CustomAuthToken(
    Jwt jwt,
    Collection<? extends GrantedAuthority> authorities,
    String name,
    String userUuid,
    String nickname,
    UserRole userRole
  ) {
    super(jwt, authorities, name);
    this.userUuid = userUuid;
    this.nickname = new Nickname(nickname);
    this.userRole = userRole;
  }
}
