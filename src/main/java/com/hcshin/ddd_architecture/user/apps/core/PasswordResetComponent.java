package com.hcshin.ddd_architecture.user.apps.core;

import org.springframework.stereotype.Service;

import com.hcshin.ddd_architecture.user.domain.entities.AppUser;
import com.hcshin.ddd_architecture.user.domain.vos.UserEmail;
import com.hcshin.ddd_architecture.user.domain.vos.UserPw;
import com.hcshin.ddd_architecture.user.infra.apis.EmailComponent;
import com.hcshin.ddd_architecture.user.infra.apis.params.EmailSendParameter;

import lombok.RequiredArgsConstructor;

/*
 * 유저가 비밀번호를 잃어버렸을 때 임시 비밀번호를 발급해주는 서비스
 * 임시 비밀번호를 이메일로 발급하고, 해당 비밀번호로 강제 변경함.
 */
@Service
@RequiredArgsConstructor
public class PasswordResetComponent {
  private final RandomCodeGenerator codeGenerator;
  private final EmailComponent emailComponent;


  public AppUser reset(AppUser user, UserEmail email) {
    String newPassword = codeGenerator.generatePasswordWithSpecialCharacters();
    user.changePassword(new UserPw(newPassword));

    EmailSendParameter param = new EmailSendParameter(
      email.getValue(),
      "임시 비밀번호가 발급되었습니다.",
      """
      임시 비밀번호: %s

      로그인 후 반드시 비밀번호를 변경해주세요.
      """.formatted(newPassword)
    );

    emailComponent.send(param);

    return user;
  }
}
