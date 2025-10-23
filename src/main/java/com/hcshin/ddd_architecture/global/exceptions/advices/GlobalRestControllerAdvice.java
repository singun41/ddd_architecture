package com.hcshin.ddd_architecture.global.exceptions.advices;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.hcshin.ddd_architecture.global.exceptions.customs.CustomExCommonBizLogic;
import com.hcshin.ddd_architecture.global.exceptions.customs.CustomExKeycloak;
import com.hcshin.ddd_architecture.global.utils.ResponseWrapper;
import com.hcshin.ddd_architecture.global.utils.StackTracePrinter;

/**
 * ExceptionHandlerExceptionResolver에서 log를 남기므로
 * 여기서 Slf4j를 사용하지 않아도 된다.
*/
// @Slf4j
@RestControllerAdvice
public class GlobalRestControllerAdvice extends ResponseEntityExceptionHandler {
  private void loggingExMessage(Exception e) {
    StackTracePrinter.print(e);
  }


  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Object> handleIllegalArgumentException(IllegalArgumentException e) {
    loggingExMessage(e);
    return ResponseEntity.internalServerError().body(ResponseWrapper.message(HttpStatus.INTERNAL_SERVER_ERROR, "Service Error"));
  }


  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<Object> handleIllegalStateException(IllegalStateException e) {
    loggingExMessage(e);
    return ResponseEntity.internalServerError().body(ResponseWrapper.message(HttpStatus.INTERNAL_SERVER_ERROR, "Service Error"));
  }


  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> handleException(Exception e) {
    loggingExMessage(e);
    return ResponseEntity.internalServerError().body(ResponseWrapper.message(HttpStatus.INTERNAL_SERVER_ERROR, "Service Error"));
  }


  @Override   // @RequestParam 또는 @PathVariable 필드의 validation 실패시
  public ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException e, HttpHeaders headers, HttpStatusCode code, WebRequest req) {
    HttpStatus status = HttpStatus.BAD_REQUEST;
    String message = e.getAllErrors().getFirst().getDefaultMessage();
    // log.error("message: {}", message);
    return ResponseEntity.badRequest().body(ResponseWrapper.message(status, message));
  }


  @Override   // @RequestBody 필드의 validation 실패시
  public ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode code, WebRequest req) {
    HttpStatus status = HttpStatus.BAD_REQUEST;
    String message = e.getAllErrors().getFirst().getDefaultMessage();
    // log.error("message: {}", message);
    return ResponseEntity.badRequest().body(ResponseWrapper.message(status, message));
  }


  // ----- ----- ----- ----- ----- CustomException ----- ----- ----- ----- ----- //


  /*
   * Keycloak 관련 예외 처리
   * Exception에서 발생한 메시지는 서버 내에서만 로그로 남기고, 유저한테 넘기는 메시지는 직접 작성해서
   * 서버의 크리티컬한 정보를 노출하지 않는다.
  */
  @ExceptionHandler(CustomExKeycloak.class)
  public ResponseEntity<Object> handleCustomExKeycloak(CustomExKeycloak e) {
    // log.warn("message: {}", e.getMessage());
    HttpStatus status;

    switch (e.getErrorCode()) {
      case USER_ID_BLANK:
        status = HttpStatus.BAD_REQUEST; // 400 Bad Request
        return ResponseEntity.badRequest().body(ResponseWrapper.message(status, "유저 아이디가 입력되지 않았습니다."));

      case USER_PW_BLANK:
        status = HttpStatus.BAD_REQUEST; // 400 Bad Request
        return ResponseEntity.badRequest().body(ResponseWrapper.message(status, "유저 비밀번호가 입력되지 않았습니다."));

      case USER_EXISTS:
        status = HttpStatus.CONFLICT; // 409 Conflict
        return ResponseEntity.status(status).body(ResponseWrapper.message(status, "이미 존재하는 유저입니다."));
      
      case USER_NOT_FOUND:
        status = HttpStatus.NOT_FOUND; // 404 Not Found
        return ResponseEntity.status(status).body(ResponseWrapper.message(status, "유저를 찾을 수 없습니다."));
      
      case CREATE_USER_FAILED:
        status = HttpStatus.BAD_REQUEST; // 400 Bad Request
        return ResponseEntity.badRequest().body(ResponseWrapper.message(HttpStatus.BAD_REQUEST, "계정 생성에 실패했습니다."));

      case SIGN_IN_FAILED:
        status = HttpStatus.UNAUTHORIZED; // 401 Unauthorized
        return ResponseEntity.status(status).body(ResponseWrapper.message(status, e.getMessage()));

      case REFRESH_TOKEN_FAILED:
        status = HttpStatus.UNAUTHORIZED; // 401 Unauthorized
        return ResponseEntity.status(status).body(ResponseWrapper.message(status, e.getMessage()));

      case CLIENT_NOT_FOUND:
        // 필요한 경우 슬랙으로 메시지를 보낼 수 있도록 설정한다.
        // slackMessageComponent.sendMessageStatusDanger("⚠️ 시스템 오류 발생", "Keycloak Client Not Found", e.getMessage());

        loggingExMessage(e);
        status = HttpStatus.INTERNAL_SERVER_ERROR; // 500 Internal Server Error
        return ResponseEntity.internalServerError().body(ResponseWrapper.message(status, "오류가 발생했습니다."));
      
      default:
        // 필요한 경우 슬랙으로 메시지를 보낼 수 있도록 설정한다.
        // slackMessageComponent.sendMessageStatusDanger("⚠️ 시스템 오류 발생", "Keycloak 알 수 없는 오류", e.getMessage());

        loggingExMessage(e);
        status = HttpStatus.INTERNAL_SERVER_ERROR; // 500 Internal Server Error
        return ResponseEntity.internalServerError().body(ResponseWrapper.message(status, "오류가 발생했습니다."));
    }
  }


  @ExceptionHandler(CustomExCommonBizLogic.class)
  public ResponseEntity<Object> handleCustomExCommonBizLogic(CustomExCommonBizLogic e) {
    HttpStatus status = HttpStatus.BAD_REQUEST;
    return ResponseEntity.badRequest().body(ResponseWrapper.message(status, e.getMessage()));
  }
}
