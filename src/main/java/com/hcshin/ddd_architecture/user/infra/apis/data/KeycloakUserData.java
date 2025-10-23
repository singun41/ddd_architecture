package com.hcshin.ddd_architecture.user.infra.apis.data;

import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.UserRepresentation;

public record KeycloakUserData(
  UserResource userResource,
  UserRepresentation userRepresentation
) {}
