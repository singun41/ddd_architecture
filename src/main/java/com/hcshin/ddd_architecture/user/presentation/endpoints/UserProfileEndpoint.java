package com.hcshin.ddd_architecture.user.presentation.endpoints;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hcshin.ddd_architecture.global.security.RoleAuthorize;
import com.hcshin.ddd_architecture.global.utils.ResponseWrapper;
import com.hcshin.ddd_architecture.user.apps.logics.UserProfileService;
import com.hcshin.ddd_architecture.user.domain.models.ProfileModel;
import com.hcshin.ddd_architecture.user.presentation.converters.UserDtoMapstruct;
import com.hcshin.ddd_architecture.user.presentation.dtos.req.ReqDtoProfile;
import com.hcshin.ddd_architecture.user.presentation.dtos.res.ResDtoProfile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "유저 프로필 API", description = "프로필 CRUD 엔드포인트")
@RestController
@RequiredArgsConstructor
@RequestMapping("/user/profile")
public class UserProfileEndpoint {
  private final UserProfileService userProfileService;
  private final UserDtoMapstruct userDtoMapstruct;


  @Operation(summary = "프로필 조회")
  @GetMapping("/v1")
  @PreAuthorize(RoleAuthorize.ALL)
  public ResponseEntity<ResponseWrapper<ResDtoProfile>> get() {
    ProfileModel model = userProfileService.get();
    ResDtoProfile dto = userDtoMapstruct.toResDtoProfile(model);
    return ResponseEntity.ok(ResponseWrapper.data(dto));
  }


  @Operation(summary = "프로필 수정")
  @PutMapping("/v1")
  @PreAuthorize(RoleAuthorize.ALL)
  public ResponseEntity<ResponseWrapper<Void>> update(
    @RequestBody @Validated ReqDtoProfile dto
  ) {
    ProfileModel model = userDtoMapstruct.toProfileModel(dto);
    userProfileService.update(model);
    return ResponseEntity.ok(ResponseWrapper.empty());
  }


  // 회원가입할 때도 사용하므로 @PreAuthorize를 사용하지 않음
  @Operation(summary = "닉네임 중복 체크")
  @GetMapping("/nickname/{nickname}/v1")
  public ResponseEntity<ResponseWrapper<Map<String, Boolean>>> isNicknameAvailable(
    @PathVariable("nickname") String nickname
  ) {
    boolean isAvailable = userProfileService.isNicknameAvailable(nickname);
    return ResponseEntity.ok(ResponseWrapper.data(Map.of("result", isAvailable)));
  }
}
