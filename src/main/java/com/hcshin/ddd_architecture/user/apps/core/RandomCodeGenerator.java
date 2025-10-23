package com.hcshin.ddd_architecture.user.apps.core;

import java.security.SecureRandom;
import java.util.concurrent.ThreadLocalRandom;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RandomCodeGenerator {
  private final SecureRandom random = new SecureRandom();
  private final String numberCharacters = "0123456789";
  private final String specialCharacters = "!@#$%&*";
  private final String alphabets = "abcdefghijklmnopqrstuvwxyz";
  private final int verificationCodeLength = 6;
  private final int passwordLength = 10;


  /**
   * <p> 랜덤 인증코드를 생성합니다. (보안 우선)
   * <p> SecureRandom 사용 - 암호학적으로 안전하지만 상대적으로 느림
   */
  public String generatePasswordWithSpecialCharacters() {
    String password = generatePassword();

    while (
      isNotContainSpecialCharacter(password) ||
      isNotContainUppercase(password)
    ) {
      password = generatePassword();
    }

    return password;
  }


  private boolean isContainSpecialCharacter(String str) {
    return StringUtils.containsAny(str, specialCharacters);
  }


  private boolean isNotContainSpecialCharacter(String str) {
    return !isContainSpecialCharacter(str);
  }


  private boolean isContainUppercase(String str) {
    return StringUtils.containsAny(str, alphabets.toUpperCase());
  }


  private boolean isNotContainUppercase(String str) {
    return !isContainUppercase(str);
  }


  private String generatePassword() {
    StringBuilder code = new StringBuilder(passwordLength);
    String passwordCharacters = numberCharacters + alphabets + alphabets.toUpperCase() + specialCharacters;

    for (int i = 0; i < passwordLength; i++) {
      code.append(passwordCharacters.charAt(random.nextInt(passwordCharacters.length())));
    }
    return code.toString();
  }


  /**
   * <p> 랜덤 인증코드를 생성합니다. (성능 우선)
   * <p> ThreadLocalRandom 사용 - 빠르지만 보안성이 상대적으로 낮음
   */
  public String generateVerificationCode() {
    StringBuilder code = new StringBuilder(verificationCodeLength);
    ThreadLocalRandom threadRandom = ThreadLocalRandom.current();
    for (int i = 0; i < verificationCodeLength; i++) {
      code.append(numberCharacters.charAt(threadRandom.nextInt(numberCharacters.length())));
    }
    return code.toString();
  }
}
