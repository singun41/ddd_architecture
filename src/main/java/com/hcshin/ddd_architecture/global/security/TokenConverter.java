package com.hcshin.ddd_architecture.global.security;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import com.hcshin.ddd_architecture.global.domain.enums.UserRole;
import com.hcshin.ddd_architecture.global.envs.KeycloakEnv;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TokenConverter implements Converter<Jwt, AbstractAuthenticationToken> {
  private final JwtGrantedAuthoritiesConverter jwtConverter = new JwtGrantedAuthoritiesConverter();
  private final KeycloakEnv keycloakEnv;


  @Override
  public AbstractAuthenticationToken convert(Jwt jwt) {
    String userUuid = jwt.getClaim("uuid");
    String nickname = jwt.getClaim("nickname");

    Collection<? extends GrantedAuthority> roleAuthorities = getRoles(jwt);

    UserRole userRole = roleAuthorities.stream().findFirst().map(e -> UserRole.ofExactName(e.getAuthority())).get();

    Collection<GrantedAuthority> authorities = Stream.concat(
      jwtConverter.convert(jwt).stream(),
      roleAuthorities.stream()
    ).collect(Collectors.toSet());
    
    return new CustomAuthToken(jwt, authorities, jwt.getClaim(JwtClaimNames.SUB), userUuid, nickname, userRole);
  }


  private Collection<? extends GrantedAuthority> getRoles(Jwt jwt) {
    Map<String, Object> resourceAccess = jwt.getClaim("resource_access");

    Set<String> roles = new HashSet<>();
    roles.addAll(extractRoles(resourceAccess));

    if(roles.isEmpty()) {
      return Set.of();
    }
    
    return roles.stream().map(role -> new SimpleGrantedAuthority(role)).collect(Collectors.toSet());
  }


  @SuppressWarnings("unchecked")
  private List<String> extractRoles(Map<String, Object> resourceAccess) {
    if(resourceAccess == null || resourceAccess.get(keycloakEnv.client()) == null) {
      return List.of();
    }

    Map<String, Object> mapRoles = (Map<String, Object>) resourceAccess.get(keycloakEnv.client());
    List<String> extractedRoles = (List<String>) mapRoles.get("roles");
    return extractedRoles;
  }
}
