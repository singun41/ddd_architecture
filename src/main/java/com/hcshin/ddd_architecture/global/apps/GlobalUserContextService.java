package com.hcshin.ddd_architecture.global.apps;

import java.security.Principal;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.hcshin.ddd_architecture.global.domain.data.LoggedInUserAttribute;
import com.hcshin.ddd_architecture.global.domain.entities.LoggedInUser;
import com.hcshin.ddd_architecture.global.events.GlobalEventPublisher;
import com.hcshin.ddd_architecture.global.events.data.UserActivityEvent;
import com.hcshin.ddd_architecture.global.infra.LoggedInUserRepository;
import com.hcshin.ddd_architecture.global.others.LogicConstants;
import com.hcshin.ddd_architecture.global.security.CustomAuthToken;
import com.hcshin.ddd_architecture.global.security.filters.IpCheckFilter;
import com.hcshin.ddd_architecture.global.utils.DatetimeUtils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GlobalUserContextService {
  private final LoggedInUserRepository loggedInUserRepository;
  private final GlobalEventPublisher eventPublisher;


  private HttpServletRequest getCurrentRequest() {
    return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
  }


  public UUID getUserUuid() {
    HttpServletRequest req = getCurrentRequest();
    Principal principal = req.getUserPrincipal();
    
    if(principal == null) {
      throw new IllegalStateException("User is not logged in.");
    }

    UUID userUuid = UUID.fromString(((CustomAuthToken)principal).getUserUuid());
    publishUserActivityEvent(userUuid, req);

    return userUuid;
  }


  public LoggedInUserAttribute getUserAttribute() {
    HttpServletRequest req = getCurrentRequest();
    Principal principal = req.getUserPrincipal();
    
    if(principal == null) {
      throw new IllegalStateException("User is not logged in.");
    }

    CustomAuthToken token = (CustomAuthToken) principal;

    UUID userUuid = UUID.fromString((token).getUserUuid());
    String nickname = token.getNickname().getValue();
    publishUserActivityEvent(userUuid, req);

    return new LoggedInUserAttribute(userUuid, nickname, token.getUserRole());
  }


  // 로그인/비로그인 유저 모두 접근 가능한 로직에서 로그인된 유저일 때 구분을 하기 위해 추가.
  // 이 메서드를 사용할 때는 이 로직으로 진입하는 엔드포인트가 SecurityConfig 에서 허용되었는지 체크.
  public UUID getUserUuidOrIgnore() {
    HttpServletRequest req = getCurrentRequest();
    Principal principal = req.getUserPrincipal();

    if(principal == null) {
      return null;
    }

    UUID userUuid = UUID.fromString(((CustomAuthToken)principal).getUserUuid());
    publishUserActivityEvent(userUuid, req);

    return userUuid;
  }


  private void publishUserActivityEvent(UUID userUuid, HttpServletRequest req) {
    eventPublisher.userActivity(
      UserActivityEvent.builder()
        .userUuid(userUuid)
        .method(req.getMethod())
        .endpoint(req.getRequestURI())
        .ip(IpCheckFilter.getIpOrigin(req))
        .userAgent(req.getHeader(LogicConstants.USER_AGENT))
        .accessTime(DatetimeUtils.now())
        .build()
    );
  }


  @Transactional(readOnly = true)
  public LoggedInUser getLoggedInUser() {
    return loggedInUserRepository.findById(getUserUuid()).orElseThrow(
      () -> new IllegalStateException("Logged in user not found.")
    );
  }
}
