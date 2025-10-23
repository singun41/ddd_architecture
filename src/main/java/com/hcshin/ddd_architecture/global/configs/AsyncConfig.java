package com.hcshin.ddd_architecture.global.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import com.hcshin.ddd_architecture.global.utils.ContextCopyDecorator;

@Configuration
public class AsyncConfig {
  public static final String ASYNC_THREAD_POOL = "asyncThreadPool";


  @Bean(name = ASYNC_THREAD_POOL)
  TaskExecutor asyncTaskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(10);
    executor.setMaxPoolSize(100);
    executor.setQueueCapacity(2_000);
    executor.setThreadNamePrefix("async-");
    executor.setTaskDecorator(new ContextCopyDecorator());
    executor.initialize();
    return executor;
  }
}
