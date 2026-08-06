#!/usr/bin/env bash
# 빌드 스크립트. SDKMAN JDK17 + Maven 사용.
set -euo pipefail
cd "$(dirname "$0")"
if [ -s "$HOME/.sdkman/bin/sdkman-init.sh" ]; then
  set +u
  source "$HOME/.sdkman/bin/sdkman-init.sh"
  set -u
fi
exec mvn clean package "$@"
