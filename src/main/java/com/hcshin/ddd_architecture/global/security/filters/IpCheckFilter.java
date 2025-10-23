package com.hcshin.ddd_architecture.global.security.filters;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.security.web.util.matcher.IpAddressMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.hcshin.ddd_architecture.global.others.LogicConstants;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Order(1)
@Component
public class IpCheckFilter extends OncePerRequestFilter {
  public static final List<IpAddressMatcher> WHITELIST = Arrays.asList(
    new IpAddressMatcher("192.0.0.0/8"),
    new IpAddressMatcher("172.0.0.0/8"),
    new IpAddressMatcher("10.0.0.0/8"),
    new IpAddressMatcher("0:0:0:0:0:0:0:1"),   // IPv6 localhost
    new IpAddressMatcher("127.0.0.1")          // IPv4 localhost
  );


  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain fc) throws ServletException, IOException {
    getRemoteIp(req);
    fc.doFilter(req, res);
  }


  public static String getRemoteIp(HttpServletRequest req) {
    String ip = getIpOrigin(req);
    if(ip == null) {
      return null;
    }

    ip = ip.replace(LogicConstants.SPACE, LogicConstants.BLANK);

    // 외부에서 요청하는 경우는 IP가 하나만 나오지만
    // 인터널이거나 클라우드 구조의 서비스끼리 내부 네트워크로 호출하는 경우는 IP가 여러개 나올 수 있다.
    // docker internal network에서는 주소가 123.123.123.123,172.110.0.3 이런 형식으로 나온다.
    // 이 때는 첫 번째 IP가 실제 요청한 원래 IP가 된다. 
    if(ip.contains(LogicConstants.COMMA)) {
      log.info("Multiple IP --> {}", ip);
      String[] ipList = ip.split(LogicConstants.COMMA);
      int i=0;
      for(String s : ipList) {
        log.info("IP[{}]: {}", i, s);
        ++i;
      }
      ip = ipList[0];
    }
    return ip;
  }


  public static String getIpOrigin(HttpServletRequest req) {
    String ip = req.getHeader("X-Forwarded-For");

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("x-real-ip");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("x-original-forwarded-for");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("Proxy-Client-IP");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("WL-Proxy-Client-IP");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("HTTP_X_FORWARDED_FOR");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("HTTP_X_FORWARDED");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("HTTP_X_CLUSTER_CLIENT_IP");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("HTTP_CLIENT_IP");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("HTTP_FORWARDED_FOR");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("HTTP_FORWARDED");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("HTTP_VIA");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getHeader("REMOTE_ADDR");
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      ip = req.getRemoteAddr();
    }

    if(StringUtils.isBlank(ip) || ip.equalsIgnoreCase(LogicConstants.UNKNOWN)) {
      log.warn("request IP is null.");
      return null;
    }

    return ip;
  }
}
