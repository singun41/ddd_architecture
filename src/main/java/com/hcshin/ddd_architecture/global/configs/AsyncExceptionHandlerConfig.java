package com.hcshin.ddd_architecture.global.configs;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;

import com.hcshin.ddd_architecture.global.exceptions.handlers.AsyncUncaughtExceptionHandlerImpl;

@Configuration
public class AsyncExceptionHandlerConfig implements AsyncConfigurer {
  @Override
  public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
    return new AsyncUncaughtExceptionHandlerImpl();
  }
}
