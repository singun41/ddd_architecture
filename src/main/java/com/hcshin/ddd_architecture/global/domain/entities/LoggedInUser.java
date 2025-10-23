package com.hcshin.ddd_architecture.global.domain.entities;

import java.util.UUID;

import org.hibernate.annotations.Immutable;

import com.hcshin.ddd_architecture.global.others.ColumnDefinitions;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Immutable
@Entity
@Table(name = "t_user")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class LoggedInUser {
  @Id
  @Column(name = ColumnDefinitions.NAME_UUID, columnDefinition = ColumnDefinitions.BINARY_16, nullable = false, updatable = false)
  private UUID uuid;
}
