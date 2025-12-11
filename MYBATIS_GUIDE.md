# MyBatis 설정 가이드

## 개요
이 프로젝트는 MyBatis를 사용하여 데이터베이스에 접근합니다.

## 구조

```
src/main/
├── java/com/brainsync/
│   ├── config/mybatis/
│   │   └── MyBatisConfig.java          # MyBatis 설정 클래스
│   └── domain/
│       ├── auth/
│       │   ├── entity/User.java        # User 엔티티
│       │   ├── mapper/UserMapper.java  # User Mapper 인터페이스
│       │   └── service/AuthService.java # User 서비스
│       ├── chatting/
│       │   ├── entity/ChatRoom.java
│       │   └── mapper/ChatRoomMapper.java
│       └── group/
│           ├── entity/ChatRoomUser.java
│           └── mapper/ChatRoomUserMapper.java
└── resources/
    ├── application.properties          # MyBatis 설정
    └── mapper/                         # Mapper XML 파일들
        ├── auth/
        │   └── UserMapper.xml
        ├── chatting/
        │   └── ChatRoomMapper.xml
        └── group/
            └── ChatRoomUserMapper.xml
```

## 주요 설정

### 1. pom.xml
```xml
<dependency>
    <groupId>org.mybatis.spring.boot</groupId>
    <artifactId>mybatis-spring-boot-starter</artifactId>
    <version>3.0.3</version>
</dependency>
```

### 2. application.properties
```properties
# MyBatis Configuration
mybatis.mapper-locations=classpath:mapper/**/*.xml
mybatis.type-aliases-package=com.brainsync.domain.**.entity
mybatis.configuration.map-underscore-to-camel-case=true
mybatis.configuration.default-fetch-size=100
mybatis.configuration.default-statement-timeout=30
```

### 3. MyBatisConfig.java
```java
@Configuration
@MapperScan(basePackages = "com.brainsync.domain.**.mapper")
public class MyBatisConfig {
}
```

## Mapper 작성 방법

### 1. Mapper 인터페이스 생성
`src/main/java/com/brainsync/domain/{도메인}/mapper/{Entity}Mapper.java`

```java
@Mapper
public interface UserMapper {
    List<User> findAll();
    User findById(@Param("id") Long id);
    int insert(User user);
    int update(User user);
    int deleteById(@Param("id") Long id);
}
```

### 2. Mapper XML 파일 생성
`src/main/resources/mapper/{도메인}/{Entity}Mapper.xml`

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">

<mapper namespace="com.brainsync.domain.auth.mapper.UserMapper">
    
    <resultMap id="userResultMap" type="com.brainsync.domain.auth.entity.User">
        <id property="id" column="id"/>
        <result property="name" column="name"/>
        <!-- 나머지 필드 매핑 -->
    </resultMap>

    <select id="findAll" resultMap="userResultMap">
        SELECT * FROM users
    </select>

    <select id="findById" resultMap="userResultMap">
        SELECT * FROM users WHERE id = #{id}
    </select>

    <insert id="insert" useGeneratedKeys="true" keyProperty="id">
        INSERT INTO users (name, email, password)
        VALUES (#{name}, #{email}, #{password})
    </insert>

    <update id="update">
        UPDATE users SET name = #{name} WHERE id = #{id}
    </update>

    <delete id="deleteById">
        DELETE FROM users WHERE id = #{id}
    </delete>

</mapper>
```

### 3. Service에서 Mapper 사용

```java
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UserMapper userMapper;

    public List<User> getAllUsers() {
        return userMapper.findAll();
    }

    @Transactional
    public User createUser(User user) {
        userMapper.insert(user);
        return user;
    }
}
```

## 주요 규칙

1. **Mapper 인터페이스 위치**: `com.brainsync.domain.{도메인}.mapper`
2. **Mapper XML 위치**: `resources/mapper/{도메인}/`
3. **namespace**: Mapper 인터페이스의 풀 패키지 경로
4. **메서드명**: XML의 id와 인터페이스의 메서드명 일치
5. **snake_case ↔ camelCase**: 자동 변환 설정됨
6. **트랜잭션**: 쓰기 작업에는 `@Transactional` 필수

## 예제 Mapper 목록

- `UserMapper`: 사용자 CRUD 작업
- `ChatRoomMapper`: 채팅방 CRUD 작업
- `ChatRoomUserMapper`: 채팅방-사용자 관계 관리

## 참고사항

- Enum 타입은 `EnumTypeHandler`를 사용하여 자동 변환
- 동적 쿼리는 `<if>`, `<choose>`, `<foreach>` 등 MyBatis 태그 사용
- 복잡한 조인은 `<association>`, `<collection>` 사용

