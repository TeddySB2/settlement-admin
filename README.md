# settlement-admin (IBM Concert 데모용, 합성)

IBM Concert 의 "팀별 취약점 배분" 데모에 쓰는 정산 관리 앱입니다. 실제 업무 앱이 아닙니다.

- 배포 위치: 데모 VM `settle-01` 의 Tomcat 9 (`mw-tomcat9`, :8081) → `/settlement/api/summary`, `/settlement/health`
- 담당: 정산개발팀 (데모 가상 인물)
- **일부 라이브러리를 일부러 오래된 버전으로 둡니다** (`pom.xml` 의 `jackson.version`, `commons-text.version`, `snakeyaml.version`). Concert 가 코드 스캔에서 찾아내고, 개발팀에 수정 PR 을 보내는 장면을 보여 주기 위해서입니다. 인터넷에 노출된 환경에 배포하지 마세요.

## 빌드

```bash
mvn -q package   # target/settlement.war
```

## 층별 담당 (데모 시나리오)

| 층 | 대상 | 담당 |
|---|---|---|
| OS | settle-01 (RHEL 9.8) | 인프라운영팀 |
| MW | Tomcat 9 / JDK 17 | 미들웨어팀 |
| App | 이 저장소 (`pom.xml` 의존성) | 정산개발팀 |
