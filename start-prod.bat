@echo off
chcp 65001 > nul
echo ============================================================
echo    신우회 홈페이지 - Oracle 운영 모드 시작
echo    Oracle SID: ORCL / HOST: WIN-8JBFI4M8NP7:1521
echo ============================================================
echo.

set JAVA_HOME=C:\Program Files\Java\jdk-17
set MAVEN_HOME=C:\Program Files\apache-maven-3.9.9
set ORACLE_HOME=C:\oracle\app\oracle\19.0.0.0\db_1
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%ORACLE_HOME%\bin;%PATH%

echo [사전확인] Oracle 리스너 상태 확인...
lsnrctl status | findstr "READY"
if %ERRORLEVEL% NEQ 0 (
    echo [경고] Oracle 리스너가 실행 중이지 않을 수 있습니다.
    echo        lsnrctl start 명령으로 리스너를 시작하세요.
    pause
)

echo.
echo [1/2] ojdbc8.jar Maven 로컬 저장소 설치...
call mvn install:install-file ^
  -Dfile="%ORACLE_HOME%\jdbc\lib\ojdbc8.jar" ^
  -DgroupId=com.oracle.database.jdbc ^
  -DartifactId=ojdbc8 ^
  -Dversion=19.0.0.0 ^
  -Dpackaging=jar -q

echo.
echo [2/2] Oracle DB 모드로 빌드 및 시작...
cd /d %~dp0
call mvn clean spring-boot:run -Dspring-boot.run.profiles=prod

pause
