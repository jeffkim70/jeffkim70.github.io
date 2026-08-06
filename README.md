# posco-gemini-connector

POSCO ECM(Documentum) → Gemini 관리형 RAG **ETL 커넥터** — 백엔드 실행형(standalone executable jar).

## 스택
- Java 17 (Temurin, SDKMAN 관리)
- Spring Boot 3.3.5 (web + actuator + validation + scheduling + jdbc)
- Documentum DFC 23.4.0000.0180
- Oracle JDBC(ojdbc11) — 색인 큐(선택, `connector.queue.enabled`)

## 패키지 표준
- 루트 = **`com.posco.ecm.<기능명>`**.

## 구조
```
posco_gemini/
├── pom.xml                 # DFC=provided, ZIP 레이아웃(PropertiesLauncher)
├── build.sh / run.sh       # 빌드/실행(run.sh: JDK17 모듈 개방 플래그 포함)
├── config/dfc.properties   # DFC docbroker 설정(런타임 loader.path 로 공급)
├── dfc-lib/                # DFC 런타임 jar(반입본 복사, .gitignore 제외)
└── src/main/java/com/posco/ecm/
    ├── PoscoGeminiApplication.java
    ├── config/   ConnectorProperties(dfc) · StagingProperties · QueueProperties
    ├── dfc/      DfcSessionFactory · DfcSessions · DfcConfig  # 세션 생성~release~clearIdentities
    ├── ecm/      EcmDocument · EcmClient   # DFC 추출(세션 Factory 라이프사이클)
    ├── acl/      AclInfo · Principal · AclMapper   # dm_acl → aclInfo
    ├── staging/  DocumentPayload · StagingWriter   # 온프렘 디스크 기록(Google Pull)
    ├── queue/    DocState · QueueItem · DocumentProcessor · QueueRepository · QueuePoller
    └── etl/      EtlService(=DocumentProcessor) · EtlController(수동 트리거)
```

## 큐(색인) 서브시스템 — connector/ 에서 이식
- **큐**: `QueueRepository.claimBatch()` = `FOR UPDATE SKIP LOCKED` 원자적 클레임 → 초기 1노드,
  향후 N노드 확장에도 문서 중복 처리 없음. `QueuePoller` 가 주기 폴링해 `DocumentProcessor` 로 dispatch.
- **ACL**: `AclMapper` = dm_acl → Vertex `aclInfo`(READ=3 임계·user/group·거부제외·3000 상한).
- **스테이징**: `StagingWriter` = 평문 + `*.meta.json` 사이드카를 온프렘 디스크에 기록 → Google 수거(Pull).
- **활성화**: 기본 `connector.queue.enabled=false`(Oracle 없이 골격 부팅). 실환경에서 true + `ORACLE_URL` 설정.
- 접합: `EtlService` = `EcmClient.fetch` → (FasooDecryptor 후속) → `AclMapper` → `StagingWriter`.
- DFC 세션: `DfcSessionFactory`(create/addIdentity/get/release/clear) + `DfcSessions.execute` 로 try/finally 보장.

## DFC 취급 원칙 (중요)
- `dfc.jar` 만 **컴파일(provided)** 의존성으로 로컬 Maven 저장소에 등록:
  `com.opentext.documentum:dfc:23.4.0000.0180`
- 나머지 DFC 런타임 jar는 fat-jar 에 넣지 않고 **`dfc-lib/` 외부 classpath**(`-Dloader.path`)로 공급.

## DFC + Spring Boot 3 통합에서 해결한 충돌 3가지 (재현 시 참고)
1. **log4j 충돌** — DFC 는 log4j2-core 를 직접 쓰는데 Boot 의 `log4j-to-slf4j` 브리지가 가로채
   `ClassCastException: SLF4JLoggerContext → log4j.core.LoggerContext`.
   → pom 에서 `log4j-to-slf4j` **제외** + `<log4j2.version>2.19.0</log4j2.version>` 로 DFC 번들과 정렬.
2. **JDK 17 모듈 캡슐화** — DFC 가 인증서 생성에 `sun.security.*` 내부 API 를 리플렉션 접근 →
   `IllegalAccessException`. → `run.sh` 의 `--add-exports/--add-opens` 플래그로 개방.
3. **Spring 버전 충돌** — `loader.path` 가 BOOT-INF 보다 우선 로드되어 DFC 번들 **spring 6.0.11** 이
   Boot 의 **6.1.14** 를 가려 `NoSuchMethodError`. → dfc-lib 에서 Boot 이 자체 제공하는
   `spring-*`, `jackson-*` 를 **`dfc-lib-excluded/` 로 격리**(Boot 최신본이 DFC 까지 서비스).

## 빌드 & 실행
```bash
./build.sh                        # mvn clean package
DA_DOCBASE=wispdm DA_USER=da_svc DA_PASS='****' ./run.sh
# 헬스: curl http://localhost:8080/actuator/health
# 수동 ETL: curl -X POST http://localhost:8080/api/etl/run
```

## 보안
- 비밀번호(`DA_PASS`)는 **환경변수로만** 주입. yml/파일 평문 금지.
- `config/dfc.properties` 의 docbroker 는 현재 연습환경(192.168.0.5:1489). 실환경 투입 시 host/port 교체.
