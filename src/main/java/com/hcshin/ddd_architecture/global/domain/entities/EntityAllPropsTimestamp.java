package com.hcshin.ddd_architecture.global.domain.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import com.hcshin.ddd_architecture.global.others.ColumnDefinitions;
import lombok.Getter;
import lombok.ToString;

@MappedSuperclass
@Getter
@ToString
public abstract class EntityAllPropsTimestamp extends EntityDefaultTimestamp {
  @Column(name = ColumnDefinitions.NAME_DELETED)
  protected boolean deleted = false;
  
  @Column(name = ColumnDefinitions.NAME_DELETED_AT, columnDefinition = ColumnDefinitions.DATETIME)
  protected LocalDateTime deletedAt;
}
