package com.hcshin.ddd_architecture.global.envs;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(value = "keycloak")
public record KeycloakEnv(
  String serverUrl,
  String adminUsername,
  String adminPassword,
  String adminCliSecret,
  String realm,
  String client,
  String clientSecret
) {}
