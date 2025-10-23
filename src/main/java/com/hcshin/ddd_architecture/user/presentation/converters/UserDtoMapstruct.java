package com.hcshin.ddd_architecture.user.presentation.converters;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.hcshin.ddd_architecture.user.domain.models.SignUpModel;
import com.hcshin.ddd_architecture.user.domain.models.ProfileModel;
import com.hcshin.ddd_architecture.user.domain.models.UserTokenModel;
import com.hcshin.ddd_architecture.user.presentation.dtos.req.ReqDtoProfile;
import com.hcshin.ddd_architecture.user.presentation.dtos.req.ReqDtoSignUp;
import com.hcshin.ddd_architecture.user.presentation.dtos.res.ResDtoProfile;
import com.hcshin.ddd_architecture.user.presentation.dtos.res.ResDtoToken;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserDtoMapstruct {
  // ----- ----- ----- ----- ----- to Model ----- ----- ----- ----- ----- //
  @Mapping(target = "category", source = "managerProps.category")
  @Mapping(target = "managerId", source = "managerProps.managerId")
  SignUpModel toUserSignUpModel(ReqDtoSignUp dto);

  ProfileModel toProfileModel(ReqDtoProfile dto);
  // ----- ----- ----- ----- ----- to Model ----- ----- ----- ----- ----- //


  // ----- ----- ----- ----- ----- to DTO ----- ----- ----- ----- ----- //
  ResDtoToken toResDtoToken(UserTokenModel model);

  @Mapping(target = "nickname", source = "nickname.value")
  @Mapping(target = "email", expression = "java(model.getMaskEmail())")
  @Mapping(target = "gender", source = "gender")
  @Mapping(target = "role", source = "role")
  @Mapping(target = "category", source = "managerProps.category")
  @Mapping(target = "managerId", source = "managerProps.managerId")
  ResDtoProfile toResDtoProfile(ProfileModel model);
  // ----- ----- ----- ----- ----- to DTO ----- ----- ----- ----- ----- //
}
