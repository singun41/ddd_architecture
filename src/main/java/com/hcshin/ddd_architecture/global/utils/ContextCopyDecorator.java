package com.hcshin.ddd_architecture.global.utils;

import java.util.Map;

import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;

/**
 * ContextCopyDecorator 클래스는 기존 thread context를 복사하여 새롭게 생성되는 thread에 넘긴다.
 * <p> <a href="https://blog.gangnamunni.com/post/mdc-context-task-decorator/"> Spring의 동기, 비동기, 배치 처리시 항상 context 를 유지하고 로깅하기</a>
 * <p> <a href="https://bcho.tistory.com/1316"> MDC를 이용하여 쓰레드별로 로그 분류하기 </a>
 */
public class ContextCopyDecorator implements TaskDecorator {
  @Override
  public Runnable decorate(Runnable runnable) {
    Map<String, String> threadContext = MDC.getCopyOfContextMap();
    return () -> {
      MDC.setContextMap(threadContext);
      runnable.run();
    };
  }
}
