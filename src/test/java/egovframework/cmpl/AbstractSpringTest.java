package egovframework.cmpl;

import org.junit.runner.RunWith;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * 서비스 통합 테스트 공통 설정.
 * 실제 운영과 같은 Spring 설정(context-*.xml)을 그대로 띄우고, DB 는 H2 내장 DB(local 프로파일)를 쓴다.
 * → 서비스 + MyBatis SQL + 트랜잭션까지 한 번에 검증된다.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath*:egovframework/spring/context-*.xml")
@ActiveProfiles("local")
public abstract class AbstractSpringTest {
}
