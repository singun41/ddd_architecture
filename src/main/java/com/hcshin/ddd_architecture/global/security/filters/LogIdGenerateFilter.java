package com.hcshin.ddd_architecture.global.security.filters;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.hcshin.ddd_architecture.global.others.LogicConstants;

@Order(0)
@Component   // 스프링 시큐리티 설정에서 .addFilterBefore 에 작성할 때는 @Order 와 @Component 를 제거.
public class LogIdGenerateFilter extends OncePerRequestFilter {   // 해당 필터는 회원의 요청을 로깅하기 위해 LOG_ID 를 생성하는 필터
  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain fc) throws ServletException, IOException {
    String logId = UUID.randomUUID().toString().replace(LogicConstants.HYPHEN, "");
    MDC.put(LogicConstants.LOG_ID, logId);
    fc.doFilter(req, res);
    MDC.clear();
  }
}
