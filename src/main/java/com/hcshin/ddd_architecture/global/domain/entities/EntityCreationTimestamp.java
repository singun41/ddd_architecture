package com.hcshin.ddd_architecture.global.domain.entities;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import com.hcshin.ddd_architecture.global.others.ColumnDefinitions;
import lombok.Getter;
import lombok.ToString;

@MappedSuperclass
@Getter
@ToString
public abstract class EntityCreationTimestamp {
  @Column(name = ColumnDefinitions.NAME_CREATED_AT, columnDefinition = ColumnDefinitions.DATETIME, nullable = false, updatable = false)
  @CreationTimestamp
  private LocalDateTime createdAt;
}
