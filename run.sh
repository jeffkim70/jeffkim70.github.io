#!/usr/bin/env bash
# POSCO-Gemini 커넥터 실행 스크립트 (백엔드 실행형)
#
#  - 빌드 산출물: target/posco-gemini-connector.jar (ZIP 레이아웃 = PropertiesLauncher)
#  - DFC 런타임 jar(dfc-lib/) 와 dfc.properties(config/) 를 loader.path 로 클래스패스에 추가
#  - 비밀번호는 환경변수 DA_PASS 로만 주입 (yml/파일에 평문 금지)
set -euo pipefail
cd "$(dirname "$0")"

# SDKMAN 으로 설치한 JDK17 사용 (init 스크립트가 미정의 변수를 참조하므로 -u 잠시 해제)
if [ -s "$HOME/.sdkman/bin/sdkman-init.sh" ]; then
  set +u
  source "$HOME/.sdkman/bin/sdkman-init.sh"
  sdk use java 17.0.20-tem >/dev/null 2>&1 || true
  set -u
fi

JAR=target/posco-gemini-connector.jar
if [ ! -f "$JAR" ]; then
  echo "[run] 빌드 산출물이 없습니다. 먼저 ./build.sh 실행" >&2
  exit 1
fi

# 접속 정보(예시) — 실제 값은 환경변수로 주입해 실행
: "${DA_DOCBASE:=}"   # 예: wispdm
: "${DA_USER:=}"      # 예: da_svc
: "${DA_PASS:=}"      # 반드시 환경변수로

# DFC 23.4 는 JDK 17 에서 내부 API 접근을 위해 아래 모듈 개방 플래그가 필요하다.
DFC_JVM_ARGS=(
  --add-exports java.base/sun.security.x509=ALL-UNNAMED
  --add-exports java.base/sun.security.pkcs=ALL-UNNAMED
  --add-exports java.base/sun.security.util=ALL-UNNAMED
  --add-exports java.base/sun.security.tools.keytool=ALL-UNNAMED
  --add-exports java.base/sun.security.rsa=ALL-UNNAMED
  --add-opens   java.base/java.lang=ALL-UNNAMED
  --add-opens   java.base/java.util=ALL-UNNAMED
  --add-opens   java.base/java.security=ALL-UNNAMED
  --add-opens   java.base/java.net=ALL-UNNAMED
)

exec java \
  "${DFC_JVM_ARGS[@]}" \
  -Dloader.path="dfc-lib/,config/" \
  -jar "$JAR" "$@"
