package com.hcshin.ddd_architecture.global.security;

public interface RoleAuthorize {
  String ADMIN = "hasAnyRole('admin')";
  String USER = "hasAnyRole('admin', 'user')";
  String MANAGER = "hasAnyRole('admin', 'manager')";
  String ALL = "hasAnyRole('admin', 'user', 'manager')";
}
