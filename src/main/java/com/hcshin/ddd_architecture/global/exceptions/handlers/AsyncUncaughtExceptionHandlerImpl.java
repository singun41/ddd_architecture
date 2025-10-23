package com.hcshin.ddd_architecture.global.exceptions.handlers;

import java.lang.reflect.Method;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;

import com.hcshin.ddd_architecture.global.utils.StackTracePrinter;

import lombok.extern.slf4j.Slf4j;

/**
 * 동기 상황에서 예외 처리는 GlobalRestControllerAdvice 에서 처리하고 있으며,
 * <P> AsyncUncaughtExceptionHandlerImpl 는 비동기 상황에서 발생한 예외의 처리를 담당하는 클래스이다.
 */
@Slf4j
public class AsyncUncaughtExceptionHandlerImpl implements AsyncUncaughtExceptionHandler {
  @Override
  public void handleUncaughtException(final Throwable e, final Method method, final Object... params) {
    if(e instanceof IllegalStateException) {
      String message = e.getMessage();
      log.info("exception = {}, message: {}", message, message);
      return;
    }

    if(e instanceof IllegalArgumentException) {
      String message = e.getMessage();
      log.info("exception = {}, message: {}", message, message);
      return;
    }

    StackTracePrinter.print(e);
  }
}
