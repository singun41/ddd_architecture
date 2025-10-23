package com.hcshin.ddd_architecture.user.infra.apis;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestClient;

import com.hcshin.ddd_architecture.global.envs.KeycloakEnv;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.ws.rs.core.HttpHeaders;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class KeycloakRestClientConfig {
  private final ObjectMapper objectMapper;
  private final KeycloakEnv keycloakEnv;


  @Bean(name = "keycloakRestClient")
  RestClient getKeycloakRestClient() {
    MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter(objectMapper);
    converter.setSupportedMediaTypes(List.of(MediaType.APPLICATION_JSON, MediaType.TEXT_HTML));
    
    return RestClient.builder()
      .baseUrl(keycloakEnv.serverUrl())
      .requestInterceptor(clientHttpRequestInterceptor())
      .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
      .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
      .messageConverters(converters -> converters.add(converter))
      .build();
  }


  private ClientHttpRequestInterceptor clientHttpRequestInterceptor() {
    return (request, body, execution) -> {
      request.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
      return execution.execute(request, body);
    };
  }
}
