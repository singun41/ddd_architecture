package com.hcshin.ddd_architecture.global.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;

import com.hcshin.ddd_architecture.global.others.LogicConstants;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class SwaggerConfig {
  @Bean
  OpenAPI openApi(
    @Value("${spring.application.name}") String appName,
    @Value("${springdoc.url}") String url,
    @Value("${springdoc.swagger-ui.desc}") String desc
  ) {
    return new OpenAPI()
    .components(
      new Components().addSecuritySchemes(
        LogicConstants.JWT,
        new SecurityScheme()
        .type(SecurityScheme.Type.HTTP)
        .scheme(LogicConstants.BEARER)
        .bearerFormat(LogicConstants.JWT)
        .in(SecurityScheme.In.HEADER)
        .name(HttpHeaders.AUTHORIZATION)
      )
    ).addSecurityItem(
      new SecurityRequirement().addList(LogicConstants.JWT)
    ).info(
      new Info()
      .title(appName)
      .description("Env: " + desc)
      .version("0.0.1")
    ).addServersItem(
      new Server().url(url).description(desc)
    );
  }
}
