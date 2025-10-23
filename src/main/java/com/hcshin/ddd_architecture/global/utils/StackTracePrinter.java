package com.hcshin.ddd_architecture.global.utils;

import org.slf4j.MDC;

import com.hcshin.ddd_architecture.global.others.LogicConstants;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StackTracePrinter {
  public static void print(Throwable e) {
    String logId = MDC.get(LogicConstants.LOG_ID);
    StringBuilder exMessage = new StringBuilder().append(e.getMessage()).append(System.lineSeparator());
    StackTraceElement[] stackTrace = e.getStackTrace();

    for(StackTraceElement ste : stackTrace) {
      exMessage.append(String.format("[%s] ", logId));
      exMessage.append(ste.toString());
      exMessage.append(System.lineSeparator());
    }

    log.error("{}", exMessage.toString());
  }
}
