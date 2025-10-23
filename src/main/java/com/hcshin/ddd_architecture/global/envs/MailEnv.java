package com.hcshin.ddd_architecture.global.envs;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(value = "spring.mail")
public record MailEnv(
  String username
) {}
