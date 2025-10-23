package com.hcshin.ddd_architecture.user.domain.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import com.hcshin.ddd_architecture.global.annotations.EntityKeyGenerator;
import com.hcshin.ddd_architecture.global.others.ColumnDefinitions;
import com.hcshin.ddd_architecture.global.utils.DatetimeUtils;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "t_user_metadata")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class UserMetadata {
  @Id
  @Column(name = ColumnDefinitions.NAME_UUID, columnDefinition = ColumnDefinitions.BINARY_16, nullable = false, updatable = false)
  @EntityKeyGenerator
  private UUID uuid;

  @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.PERSIST)
  @JoinColumn(name = ColumnDefinitions.NAME_USER_UUID, columnDefinition = ColumnDefinitions.BINARY_16, nullable = false, updatable = false, unique = true)
  private AppUser user;

  @Column(name = "c_method", length = 10)
  private String method;

  @Column(name = "c_endpoint", length = 200)
  private String endpoint;

  @Column(name = "c_ip", length = 50)
  private String ip;

  @Column(name = "c_user_agent", length = 500)
  private String userAgent;

  @Column(name = "c_last_accessed_at", nullable = false)
  private LocalDateTime lastAccessedAt;


  public UserMetadata(AppUser user) {
    this.user = user;
    this.lastAccessedAt = DatetimeUtils.now();
  }


  public void updateLastAccessed(String method, String endpoint, String ip, String userAgent) {
    this.method = method;
    this.endpoint = endpoint;
    this.ip = ip;
    this.userAgent = userAgent;
    this.lastAccessedAt = DatetimeUtils.now();
  }
}
