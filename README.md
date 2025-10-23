# DDD 아키텍처
- 그동안의 경험을 토대로 좀 더 나은 방법이 뭘까 고민하면서 만들게 된 DDD 구조입니다.
- 만들고 나서 보니 헥사고날 아키텍처가 지향하는 구조와 약간 비슷한거 같았습니다.
- 핵심은 '의존성은 내부로만 향한다', '비즈니스 로직은 도메인 엔티티, 영속성 엔티티에 두고 서비스는 로직의 흐름을 다룬다' 입니다.


### 파일 및 폴더 구조
- 패키지는 공통부분 폴더(global)와 각 도메인에 해당하는 네이밍의 폴더로 나뉨
  - global: 프로젝트 전반에 공통적으로 사용되는 프로젝트 설정, 공용 도메인 클래스, 공용 데이터 클래스 등
  - 도메인에 해당하는 폴더(예: user, post 등)
- 기본 구조는 다음과 같음
  - 도메인 루트 폴더
    - apps : 서비스 클래스들
      - core : 로직의 핵심 부분을 담당하는 서비스
      - helpers : Mapstruct, AttributeConverter, Converter 등
      - transactions : 엔티티들을 불러오고 저장하는 단순 트랜잭션 서비스
        - xxxLoadService.java : 엔티티를 조회하는 서비스, @Transactional(readOnly=true)
        - xxxPersistService.java : 엔티티를 저장하는 서비스, @Transactional
      - caches : 캐싱을 담당하는 서비스
        - xxxCache.java : 캐싱을 담당하는 서비스 클래스, transactions의 xxxLoadService 클래스를 이용해서 모델 또는 데이터로 치환해서 캐싱
        - xxxCacheCleaner.java : 캐시된 데이터를 지우는 클래스
      - logics : apps 패키지 내 서비스들과 domain의 엔티티 및 데이터, 모델 등을 이용해서 로직룰 완성하고 핸들링하는 서비스 클래스들
      - schedulers : 스케줄링 클래스, @Scheduled
      - dtos : 다른 도메인으로 응답할 때 사용할 데이터 클래스. 컨트롤러의 응답용 DTO와 구분함.(접두사: AppDto, 예시: AppDtoPost.java)
      - events : 이벤트와 관련된 클래스들, 리스너와 퍼블리셔는 여기에 위치
        - data : 이벤트 데이터 클래스들(접미사: Event, 예시: UserActivityEvent.java)
    - domain : 도메인 객체들
      - data : 인프라를 통해 불러온 데이터 클래스, JPA데이터 프록시 클래스의 매핑 클래스(상속하지 않고 helper클래스를 이용해서 변환)
      - entities : JPA 엔티티. 비즈니스 로직이 포함됨
      - vos : 엔티티나 모델, 기타 여러 곳에서 사용할 값 객체, 불변 클래스, 비즈니스 로직 포함 가능
      - enums : 엔티티나 로직에서 필요한 enum 클래스들
      - models : 도메인 엔티티. 비즈니스 로직을 포함한 데이터 클래스, 캐싱을 위한 용도로도 사용
    - infra : 리포지터리 클래스, 외부 API를 호출하는 클래스 등
      - repositories : JPA, QueryDsl 클래스
        - proxies : JPA를 이용해서 네이티브로 불러온 데이터 프록시 클래스들
      - apis : API 호출 클래스(RestClient, FeignClient 등)
        - data : API를 통해 가져온 데이터 클래스
        - params : API를 호출할 때 필요한 파라미터 클래스
      - events : infra 레벨에서 apps 레벨로의 이벤트 발행이 필요할 때. 이 때 여기에 인프라 레벨에서만 사용하는 이벤트 퍼블리싱 객체를 선언. 리스닝은 apps 레벨에서 처리.
    - presentation : 컨트롤러 클래스
      - converters : 서비스의 리턴객체를 DTO로 변경하는 컨버터 클래스(Mapstruct 등, 예시: PostDtoMapstruct.java)
      - views : 서버사이드 페이지를 연결하는 컨트롤러 클래스, 이 프로젝트는 타임리프를 사용함.(접미사: ViewController, 예시: UserSettingViewController)
      - endpoints : REST 컨트롤러 클래스들(접미사: Endpoint, 예시: UserSettingEndpoint)
      - dtos : 컨트롤러를 통해 요청/응답되는 데이터 전용 클래스.
        - req : 요청(request)시 필요한 파라미터 DTO 클래스(접두사: ReqDto, 예시: ReqDtoPost.java). dto로 들어와서 DtoMapstruct를 통해 model 객체로 전환
        - res : 응답(response)로 리턴되는 DTO 클래스(접두사: ResDto, 예시: ResDtoPost.java). model이나 data 객체가 DtoMapstruct를 통해 dto 객체로 전환

### 계층별/패키지별 이동
- presentation → apps(infra는 여기에서 활용하는 도구 패키지) → domain
- domain → apps → presentation
- A패키지에서 B패키지로 데이터가 필요할 경우
  - 기본적으로 B패키지에서 해당 데이터를 소유한 엔티티를 별도로 구현해서 사용
  - 별도로 구현해도 동일한 로직이 똑같이 필요한 경우는 A패키지의 apps.dtos 폴더의 dto 클래스를 받거나 이벤트 리스너를 사용해서 global 패키지의 events.data 클래스를 수신

### 로직 핸들링
- apps 패키지의 서비스 클래스들을 사용할 때
  - 기본적인 로직의 흐름은 logics 폴더 내 서비스 클래스가 핸들링.
    - logics에 위치한 서비스들이 transactions에 위치한 서비스들을 이용해서 데이터를 불러오고 도메인 엔티티 또는 JPA 엔티티의 비즈니스 로직을 호출한 뒤 저장함.
  - 로직들에서 가장 중요한 부분을 별도 분리하거나 캡슐화 해야 한다면 core 패키지에 서비스로 분리.
  - 스케줄링이 필요한 로직이 있으면 schedulers에 위치한 서비스가 별도 로직을 구현하거나 기존 logics 서비스의 메서드를 호출함.
  - 이벤트 발행이 필요하면 events.publishers에 위치한 서비스를 logics에 위치한 서비스가 publisher 서비스를 호출함.
  - 이벤트 수신이 필요하면 events.listeners에 위치한 서비스가 별도 로직을 구현하거나 logics에 위치한 서비스의 메서드를 호출함.
- 비즈니스 로직을 작성할 때
  - 요청으로 들어왔을 때 체크해야 하는 로직은 dto, model 객체에 구현
  - 핵심 비즈니스 로직은 JPA 엔티티 내부에 구현
  - JPA 엔티티 내부에 구현할 수 없는 경우는 logics 또는 core에 위치한 서비스에서 구현

### 네이밍 규칙
- 일반적인 자바, 스프링부트에서 권고하는 네이밍 규칙을 그대로 사용함.
- JPA 엔티티 클래스, enum 클래스, vo 클래스의 네이밍은 도메인이나 로직, 역할을 표현하는 단어 자체로 사용함.
  - 예시: Post.java, Gender.java, Price.java
- 도메인 엔티티 클래스인 Model 객체는 접미사 'Model'을 붙임.
  - 예시: PostModel.java
- 프레임워크에서 정해둔 역할이 있는 클래스는 도메인이나 로직을 표현하는 단어를 앞에 쓰고 뒤에 역할명을 작성.
  - 서비스 클래스 예시
    - 로직 핸들링 : UserService.java
    - 트랜잭션 불러오기 전용 : PostLoadService.java
    - 트랜잭션 저장하기 전용 : PostPersistService.java
  - 리포지터리 클래스 예시 : PostRepository.java
  - 컨트롤러 클래스 예시 : UserSettingEndpoint.java
- 예외 사항
  - Dto 클래스: presentation 계층과 apps 계층에서 dto 패키지가 존재하기 때문에 구분이 필요함.
    - presentation 계층의 dto는 요청/응답을 구분하는 접두사에 'Dto'를 붙이고 그 뒤에 도메인명이나 로직을 포함하는 단어를 붙임.
      - 예시: ReqDtoPassword.java, ResDtoUserProfile.java
    - apps 계층의 dto는 'AppDto'를 접두사 이후에 도메인이나 로직을 표현하는 단어를 붙임.
      - 예시: AppDtoPost.java

### 코드 작성 규칙
- 일반적인 자바, 스프링부트에서 권고하는 코드 작성 규칙을 그대로 사용함.
- 변수를 선언한 라인과 이후에 메서드가 오는 라인은 2줄을 띄움.
- 메서드와 메서드는 2줄을 띄움.
- apps 패키지의 서비스 클래스들의 메서드들의 반환 타입 정의.
  - get 또는 find로 시작하고 뒤에 로직을 설명하는 메서드명을 붙임.
  - get은 참조변수에 해당하는 객체를 직접 반환하고 null 가능함.
  - find는 Optional<참조변수>를 반환.
- Mapstruct 클래스의 메서드는 반환형 클래스명칭을 접미사로 붙임.
  - 예시: PostOfferModel toPostOfferModel(ReqDtoPostOffer dto);
- 특별히 생성자 내에서 로직을 구현할 것이 아니라면 모든 변수를 받는 생성자나 기본 생성자는 모두 org.projectlombok 라이브러리를 사용
- 게터, 세터도 특별한 로직이 추가될 것이 아닌 기본형태라면 org.projectlombok 라이브러리를 사용

### 라이브러리
- 문자열을 검사할 때는 org.apache.commons:commons-lang3를 주로 사용함.
- 컬렉션을 검사할 때는 org.apache.commons:commons-collections4를 주로 사용함.
- 객체간 단순변환할 때는 보일러 플레이트를 줄여주는 org.mapstruct:mapstruct를 사용함.
- JPA에서 복잡한 쿼리메서드는 QueryDsl을 사용함.
- 데이터 객체의 캐싱은 com.github.ben-manes.caffeine을 사용함.
- API 명세는 Swagger를 사용함.
