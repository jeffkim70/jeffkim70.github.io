# DFC jar를 로컬 Maven 저장소에 등록 (Maven Central 미배포 대응)
# 사용: powershell -ExecutionPolicy Bypass -File .\scripts\install-dfc.ps1
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$Ver = "23.4.0000.0180"
$Src = Join-Path $Root "dfc-lib\dfc.jar"
$Repo = Join-Path $env:USERPROFILE ".m2\repository\com\opentext\documentum\dfc\$Ver"

if (-not (Test-Path $Src)) {
    throw "dfc.jar 없음: $Src  (반입본을 dfc-lib/ 에 복사한 뒤 다시 실행)"
}

New-Item -ItemType Directory -Force -Path $Repo | Out-Null
Copy-Item -Force -LiteralPath $Src -Destination (Join-Path $Repo "dfc-$Ver.jar")
$pom = @"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.opentext.documentum</groupId>
  <artifactId>dfc</artifactId>
  <version>$Ver</version>
</project>
"@
[System.IO.File]::WriteAllText((Join-Path $Repo "dfc-$Ver.pom"), $pom)
Get-ChildItem $Repo -Filter "*.lastUpdated" | Remove-Item -Force
Write-Host "OK: com.opentext.documentum:dfc:$Ver 등록 완료 ($Repo)"
