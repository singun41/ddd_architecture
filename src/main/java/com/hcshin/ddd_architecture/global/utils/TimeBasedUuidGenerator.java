package com.hcshin.ddd_architecture.global.utils;

import java.nio.ByteBuffer;
import java.util.EnumSet;
import java.util.UUID;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;

import com.fasterxml.uuid.Generators;

import com.hcshin.ddd_architecture.global.others.LogicConstants;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/*
 * UUID를 시간 기반으로 생성하는 유틸리티 클래스
 * 랜덤 UUID를 사용해서 엔티티를 저장하게 되면 DB에서 인덱스 단편화가 발생할 수 있다.
 * 시간 기반 UUID를 사용하면 이러한 단편화를 신경쓰지 않고 키 값으로 사용할 수 있다.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TimeBasedUuidGenerator implements BeforeExecutionGenerator {
  public static final String NAME = "timeBasedUuidGenerator";


  @Override
  public Object generate(SharedSessionContractImplementor session, Object owner, Object currentValue, EventType eventType) {
    return get();
  }


	@Override
  public EnumSet<EventType> getEventTypes() {
    return EnumSet.of(EventType.INSERT);
  }


  public static UUID get() {
    UUID uuid = Generators.timeBasedGenerator().generate();
    String[] arrUuid = uuid.toString().split(LogicConstants.HYPHEN);

    return UUID.fromString(
      new StringBuilder()
      .append(arrUuid[2])
      .append(arrUuid[1])
      .append(arrUuid[0])
      .append(arrUuid[3])
      .append(arrUuid[4])
      .insert( 8, LogicConstants.HYPHEN)
      .insert(13, LogicConstants.HYPHEN)
      .insert(18, LogicConstants.HYPHEN)
      .insert(23, LogicConstants.HYPHEN)
      .toString()
    );
  }


  public static String getWithoutHyphen() {
    UUID uuid = Generators.timeBasedGenerator().generate();
    String[] arrUuid = uuid.toString().split(LogicConstants.HYPHEN);
    return new StringBuilder()
    .append(arrUuid[2])
    .append(arrUuid[1])
    .append(arrUuid[0])
    .append(arrUuid[3])
    .append(arrUuid[4])
    .toString()
    .substring(8);
  }


  public static byte[] toByteArray(UUID uuid) {
    ByteBuffer buffer = ByteBuffer.wrap(new byte[16]);
    buffer.putLong(uuid.getMostSignificantBits());
    buffer.putLong(uuid.getLeastSignificantBits());
    return buffer.array();
  }
}
