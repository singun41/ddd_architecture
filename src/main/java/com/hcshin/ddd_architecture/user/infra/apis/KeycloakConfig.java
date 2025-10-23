package com.hcshin.ddd_architecture.user.infra.apis;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.hcshin.ddd_architecture.global.envs.KeycloakEnv;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class KeycloakConfig {
  private final KeycloakEnv keycloakEnv;


  @Bean
  Keycloak getKeycloak() {
    return KeycloakBuilder.builder()
      .serverUrl(keycloakEnv.serverUrl())
      .realm("master")
      .username(keycloakEnv.adminUsername())
      .password(keycloakEnv.adminPassword())
      .clientId("admin-cli")
      .clientSecret(keycloakEnv.adminCliSecret())
      .grantType("password")
      .build();
  }
}
