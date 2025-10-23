package com.hcshin.ddd_architecture.global.security;

import java.util.Arrays;
import java.util.function.Supplier;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.core.GrantedAuthorityDefaults;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.hcshin.ddd_architecture.global.others.LogicConstants;
import com.hcshin.ddd_architecture.global.security.filters.IpCheckFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
  private final TokenConverter tokenConverter;


  private final String[] permitAllUrl = {
    "/favicon.ico",
    "/resource/**",

    "/user/auth/sign-up/**",
    "/user/auth/sign-in/**",
    "/user/auth/refresh-token/**",
  };

  // 로그인하지 않아도 접근할 수 있는 URL (GET 요청만 허용)
  private final String[] permitGetUrl = {
    "/posts/**", // 예시: 게시판의 게시글 목록
  };

  // 내부망 또는 특정 IP 대역에서만 접근을 허용하는 URL
  private final String[] whitelistUrl = {
    // 스웨거 페이지의 경우 사파리브라우저에서는 접속해도 엔드포인트 목록이 보이지 않는 문제가 있다.
    // URL의 맨 끝에 오는 슬래시 때문에 사파리 브라우저에는 보이지 않는 것이므로
    // 스웨거 페이지는 크롬 브라우저로 접속하도록 한다.
    // WebConfig 를 오버라이드한 configurer.setUseTrailingSlashMatch(true) 이 코드를 쓰라고 하는데
    // 스프링 시큐리티 6.0부터 deprecated 됐기 때문에 사용하지 않는다.
    "/actuator/**",
    "/swagger-ui/**",
    "/v3/api-docs/**",
  };


  @Bean
  @Profile("prod")
  SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
    .httpBasic(t -> t.disable())
    .formLogin(t -> t.disable())
    .csrf(csrf -> csrf.disable())
    .cors(cors -> cors.configurationSource(corsConfigurationSource()))
    .oauth2ResourceServer(t -> t.jwt(jwt -> jwt.jwtAuthenticationConverter(tokenConverter)))
    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    .authorizeHttpRequests(auth -> auth
      .requestMatchers(permitAllUrl).permitAll()
      .requestMatchers(HttpMethod.GET, permitGetUrl).permitAll() // GET 요청만 허용
      .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
      .requestMatchers(whitelistUrl).access(this::isWhitelist)
      .anyRequest().authenticated()
    );

    return http.build();
  }


  @Bean
  @Profile("local")
  SecurityFilterChain filterChainTestServerOnly(HttpSecurity http) throws Exception {
    http
    .httpBasic(t -> t.disable())
    .formLogin(t -> t.disable())
    .csrf(csrf -> csrf.disable())
    .cors(cors -> cors.configurationSource(corsConfigurationSource()))
    .oauth2ResourceServer(t -> t.jwt(jwt -> jwt.jwtAuthenticationConverter(tokenConverter)))
    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    .authorizeHttpRequests(auth -> auth
      .requestMatchers(whitelistUrl).permitAll()
      .requestMatchers(permitAllUrl).permitAll()
      .requestMatchers(HttpMethod.GET, permitGetUrl).permitAll() // GET 요청만 허용
      .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
      .anyRequest().authenticated()
    );

    return http.build();
  }


  private AuthorizationDecision isWhitelist(Supplier<Authentication> auth, RequestAuthorizationContext context) {
    String remoteIp = IpCheckFilter.getRemoteIp(context.getRequest());
    boolean result = IpCheckFilter.WHITELIST.stream().map(
      ip -> ip.matches(remoteIp)
    ).filter(
      e -> e   // true만 필터링
    ).findAny().orElse(false);

    return new AuthorizationDecision(result);
  }


  private CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("*")); // 모든 origin 허용
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.addAllowedHeader("*"); // 모든 header 허용
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }


  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }


  /*
   * ROLE_ 접두사를 제거하기 위한 설정
   */
  @Bean
  GrantedAuthorityDefaults grantedAuthorityDefaults() {
    return new GrantedAuthorityDefaults(LogicConstants.BLANK);
  }
}
