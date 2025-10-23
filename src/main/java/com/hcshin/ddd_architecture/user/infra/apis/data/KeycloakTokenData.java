package com.hcshin.ddd_architecture.user.infra.apis.data;

import com.fasterxml.jackson.annotation.JsonProperty;

public record KeycloakTokenData(
  @JsonProperty("access_token")
  String accessToken,
  
  @JsonProperty("expires_in")
  long expiresIn,
  
  @JsonProperty("refresh_expires_in")
  long refreshExpiresIn,
  
  @JsonProperty("refresh_token")
  String refreshToken,
  
  @JsonProperty("token_type")
  String tokenType
) {}
