package com.hcshin.ddd_architecture.global.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.hibernate.annotations.IdGeneratorType;

import com.hcshin.ddd_architecture.global.utils.TimeBasedUuidGenerator;

/*
 * Hibernate 6.5부터 엔티티 클래스에 커스텀 Generator 사용방법이 변경됐다.
 * 기존에 사용하던 @GenericGenerator 어노테이션이 deprecated 되었다.
 * 그래서 커스텀 어노테이션을 만들고 엔티티에서는
 * 기존에 사용하던 @GeneratedValue, @GenericGenerator 대신 @EntityKeyGenerator 어노테이션을 사용한다.
 */
@IdGeneratorType(TimeBasedUuidGenerator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.FIELD})
public @interface EntityKeyGenerator {
  
}
