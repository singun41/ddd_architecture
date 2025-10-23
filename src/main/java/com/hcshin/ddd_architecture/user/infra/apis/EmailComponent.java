package com.hcshin.ddd_architecture.user.infra.apis;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.hcshin.ddd_architecture.global.envs.MailEnv;
import com.hcshin.ddd_architecture.user.infra.apis.params.EmailSendParameter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailComponent {
  private final JavaMailSender mailSender;
  private final MailEnv mailEnv;


  public boolean send(EmailSendParameter param) {
    try {
      SimpleMailMessage message = new SimpleMailMessage();
      message.setFrom(mailEnv.username()); // naver 메일 쓸 때는 from을 설정해줘야 함. gmail은 없어도 됨.
      message.setTo(param.email());
      message.setSubject(param.title());
      message.setText(param.content());
      
      mailSender.send(message);
      log.info("이메일 전송 성공: {}", param.email());
      return true;
      
    } catch (Exception e) {
      log.error("이메일 전송 실패: {}", param.email(), e);
      return false;
    }
  }
}
