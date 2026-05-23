# common-security-lib

Spring MVC 도메인 서비스가 API Gateway에서 검증 후 전달한 사용자 컨텍스트 헤더를 표준 방식으로 사용할 수 있게 하는 Kotlin 기반 공통 라이브러리입니다.

이 라이브러리는 JWT를 검증하지 않습니다. JWT 검증과 클라이언트가 보낸 `X-User-*` 헤더 제거는 API Gateway 책임입니다. 이 라이브러리는 Gateway 뒤의 내부 서비스에서만 사용한다는 전제를 가집니다.

## Features

- `UserContext`
- `@CurrentUser`
- `SecurityHeaderNames`
- `CurrentUserArgumentResolver`
- Spring Boot AutoConfiguration
- `MissingUserContextException`

## Headers

Gateway는 인증된 요청에 아래 헤더를 전달해야 합니다.

| Header | Description |
| --- | --- |
| `X-User-Id` | 사용자 ID |
| `X-User-Email` | 사용자 이메일 |
| `X-User-Roles` | 콤마로 구분된 역할 목록 |
| `X-Account-Status` | 계정 상태 |

## Gradle

로컬 Maven 저장소에 게시합니다.

```bash
./gradlew publishToMavenLocal
```

도메인 서비스에서 의존성을 추가합니다.

```kotlin
dependencies {
    implementation("com.dbwp031:common-security-lib:0.0.1-SNAPSHOT")
}
```

## Usage

Spring Boot MVC 서비스에서는 AutoConfiguration으로 `CurrentUserArgumentResolver`가 자동 등록됩니다.

```kotlin
@GetMapping("/me")
fun me(@CurrentUser userContext: UserContext): UserContext {
    return userContext
}
```

컨텍스트가 선택적인 엔드포인트는 `required = false`를 사용할 수 있습니다.

```kotlin
@GetMapping("/optional")
fun optional(@CurrentUser(required = false) userContext: UserContext?): UserContext? {
    return userContext
}
```

필수 헤더가 없거나 일부만 전달되면 `MissingUserContextException`이 발생합니다.
