package com.hcshin.ddd_architecture.user.apps.transactions;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hcshin.ddd_architecture.user.domain.entities.UserMetadata;
import com.hcshin.ddd_architecture.user.domain.entities.UserProfile;
import com.hcshin.ddd_architecture.user.domain.models.SignUpModel;
import com.hcshin.ddd_architecture.user.infra.repositories.AppUserRepository;
import com.hcshin.ddd_architecture.user.infra.repositories.UserMetadataRepository;
import com.hcshin.ddd_architecture.user.infra.repositories.UserProfileRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserPersistService {
  private final UserProfileRepository userProfileRepository;
  private final UserMetadataRepository userMetadataRepository;
  private final AppUserRepository appUserRepository;


  @Transactional
  public UserProfile createUser(SignUpModel model) {
    UserProfile userProfile = switch(model.getRole()) {
      case USER -> UserProfile.createUser(
        model.getId(), model.getPw(), model.getNickname(),
        model.getEmail(), model.getBirthYear(), model.getGender()
      );

      case MANAGER -> UserProfile.createManager(
        model.getId(), model.getPw(), model.getNickname(),
        model.getEmail(), model.getBirthYear(), model.getGender(),
        model.getManagerProps()
      );

      default -> throw new IllegalArgumentException("Invalid user role");
    };

    UserMetadata metadata = userProfile.getMetadata();

    userProfileRepository.save(userProfile);
    userMetadataRepository.save(metadata);

    return userProfile;
  }


  /**
   * <p> 또한 profile을 명시적으로 delete를 해주고 난 후에 user를 delete 해야 한다.
   * DB에서 CASCADE 설정이 되어 있다고 해서 profile delete 없이 user 만 delete를 하면 이 역시도 delete가 발생하지 않는다.
   * 이유는 JPA의 영속성 컨텍스트에서는 profile에 여전히 user가 참조되고 있기 때문이다.
   * 
   * 그래서 profile을 먼저 delete 하고 난 후에 user를 delete 를 써준다.
   * @param profile
   */
  @Transactional
  public void deleteUser(UserProfile profile) {
    userProfileRepository.delete(profile);
    appUserRepository.delete(profile.getUser());
  }
}
