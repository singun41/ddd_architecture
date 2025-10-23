package com.hcshin.ddd_architecture.global.exceptions.customs;

/*
 * 일반적인 비즈니스 로직 예외 처리 클래스
 * 예상치 못한 예외상황이 발생할 때는 로깅을 남겨야 하지만
 * 비즈니스 로직에 의해서 정상적으로 처리되는 예외 상황에서는 로깅을 남길 필요가 없다.
 * 따라서 이 예외 클래스는 로깅을 남기지 않는 비즈니스 로직 예외 처리에 사용된다.
 */
public class CustomExCommonBizLogic extends RuntimeException {
  public CustomExCommonBizLogic(String message) {
    super(message);
  }
}
