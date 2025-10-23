package com.hcshin.ddd_architecture.user.presentation.endpoints;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hcshin.ddd_architecture.global.dtos.req.GlobalReqDtoString;
import com.hcshin.ddd_architecture.global.security.RoleAuthorize;
import com.hcshin.ddd_architecture.global.utils.ResponseWrapper;
import com.hcshin.ddd_architecture.user.apps.logics.UserAuthService;
import com.hcshin.ddd_architecture.user.domain.models.SignUpModel;
import com.hcshin.ddd_architecture.user.domain.models.UserTokenModel;
import com.hcshin.ddd_architecture.user.domain.vos.UserEmail;
import com.hcshin.ddd_architecture.user.presentation.converters.UserDtoMapstruct;
import com.hcshin.ddd_architecture.user.presentation.dtos.req.ReqDtoUserInfo;
import com.hcshin.ddd_architecture.user.presentation.dtos.req.ReqDtoPassword;
import com.hcshin.ddd_architecture.user.presentation.dtos.req.ReqDtoSignIn;
import com.hcshin.ddd_architecture.user.presentation.dtos.req.ReqDtoSignUp;
import com.hcshin.ddd_architecture.user.presentation.dtos.res.ResDtoToken;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "유저 인증 API", description = "회원가입, 로그인, 토큰 리프레시 등")
@RestController
@RequiredArgsConstructor
@RequestMapping("/user/auth")
public class UserAuthEndpoint {
  private final UserAuthService userAuthService;
  private final UserDtoMapstruct userDtoMapstruct;


  @Operation(summary = "아이디 중복 체크")
  @GetMapping("/user-id/{userId}/v1")
  public ResponseEntity<ResponseWrapper<Map<String, Boolean>>> isUserIdAvailable(
    @PathVariable("userId") String userId
  ) {
    boolean isAvailable = userAuthService.isUserIdAvailable(userId);
    return ResponseEntity.ok(ResponseWrapper.data(Map.of("result", isAvailable)));
  }


  @Operation(summary = "회원가입")
  @PostMapping("/sign-up/v1")
  public ResponseEntity<ResponseWrapper<Void>> signUp(
    @RequestBody @Validated ReqDtoSignUp dto
  ) {
    SignUpModel model = userDtoMapstruct.toUserSignUpModel(dto);
    userAuthService.signUp(model);
    return ResponseEntity.ok(ResponseWrapper.empty());
  }


  @Operation(summary = "로그인")
  @PostMapping("/sign-in/v1")
  public ResponseEntity<ResponseWrapper<ResDtoToken>> signIn(
    @RequestBody @Validated ReqDtoSignIn dto
  ) {
    UserTokenModel tokenModel = userAuthService.signIn(dto.id(), dto.pw());
    ResDtoToken resDtoUserToken = userDtoMapstruct.toResDtoToken(tokenModel);
    return ResponseEntity.ok(ResponseWrapper.data(resDtoUserToken));
  }


  @Operation(summary = "토큰 리프레시")
  @PostMapping("/refresh-token/v1")
  public ResponseEntity<ResponseWrapper<ResDtoToken>> refreshToken(
    @RequestBody @Validated GlobalReqDtoString dto
  ) {
    UserTokenModel tokenModel = userAuthService.refreshToken(dto.value());
    ResDtoToken resDtoUserToken = userDtoMapstruct.toResDtoToken(tokenModel);
    return ResponseEntity.ok(ResponseWrapper.data(resDtoUserToken));
  }


  @Operation(summary = "패스워드 변경")
  @PostMapping("/change-password/v1")
  @PreAuthorize(RoleAuthorize.ALL)
  public ResponseEntity<ResponseWrapper<Void>> changePassword(
    @RequestBody @Validated ReqDtoPassword dto
  ) {
    userAuthService.changePassword(dto.current(), dto.newer());
    return ResponseEntity.ok(ResponseWrapper.empty());
  }


  @Operation(summary = "패스워드 재설정", description = """
    패스워드를 시스템에서 강제로 변경.
    
    아이디와 이메일을 입력받아 해당 유저가 존재하는지 확인.

    존재하면 임시 패스워드를 생성해서 강제 업데이트 후 이메일로 전송.
  """)
  @PostMapping("/reset-password/v1")
  public ResponseEntity<ResponseWrapper<Void>> resetPassword(
    @RequestBody @Validated ReqDtoUserInfo dto
  ) {
    userAuthService.resetPassword(
      dto.id(), new UserEmail(dto.email())
    );
    return ResponseEntity.ok(ResponseWrapper.empty());
  }


  @Operation(summary = "회원 탈퇴")
  @PostMapping("/unsubscribe/v1")
  public ResponseEntity<ResponseWrapper<Void>> unsubscribe() {
    userAuthService.unsubscribe();
    return ResponseEntity.ok(ResponseWrapper.empty());
  }
}
