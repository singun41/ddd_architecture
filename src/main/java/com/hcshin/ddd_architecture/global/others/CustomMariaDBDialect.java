package com.hcshin.ddd_architecture.global.others;

import org.hibernate.dialect.DatabaseVersion;
import org.hibernate.dialect.MariaDBDialect;

/*
 * Hibernate 최신 버전 사용시 MariaDB의 특정버전인 Dialect 클래스가 deprecated 됐으며 MariaDBDialect 를 사용하라는 메시지가 나온다.
 * <p> MariaDBDialect 를 그대로 사용할 때 문제점이 하나 있는데
 * <p> 만약 UUID 타입을 binary(16) 으로 설정한 경우 JPA insert를 진행할 때
 * <p> "Data too long" 이라는 에러가 발생한다.
 * <p> 추가로 QueryDsl에서 enum where 절 조건문도 에러가 발생한다.
 * <p> 이를 해결하기 위해 이 클래스를 만들고 아래에 사용하는 MariaDB의 버전을 명시하면 된다.
 * <p> 그리고 application.yml 에서 hibernate.dialect 를 이 클래스로 지정해주면 된다.
 */
public class CustomMariaDBDialect extends MariaDBDialect {
  public CustomMariaDBDialect() {
    // 여기에 버전을 명시.
    super(DatabaseVersion.make(0, 0));
  }


  @Override
  public boolean supportsCascadeDelete() {
    return true;
  }


  @Override
	public boolean supportsSkipLocked() {
		return true;
	}
}
