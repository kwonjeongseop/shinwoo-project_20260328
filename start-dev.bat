@echo off
chcp 65001 > nul
echo ============================================================
echo    대한법률구조공단 신우회 홈페이지 - 개발 서버 시작
echo    컴퓨터: WIN-8JBFI4M8NP7 / 사용자: kwonh
echo ============================================================
echo.

set JAVA_HOME=C:\Program Files\Java\jdk-17
set MAVEN_HOME=C:\Program Files\apache-maven-3.9.9
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%

echo [1/3] Java 버전 확인...
java -version 2>&1 | findstr version
if %ERRORLEVEL% NEQ 0 (
    echo [오류] Java를 찾을 수 없습니다. JAVA_HOME을 확인하세요.
    pause
    exit /b 1
)

echo.
echo [2/3] Maven 의존성 다운로드 및 빌드...
cd /d %~dp0
call mvn clean package -DskipTests -q
if %ERRORLEVEL% NEQ 0 (
    echo [오류] 빌드에 실패했습니다. 아래 명령어로 상세 로그 확인:
    echo   mvn clean package -DskipTests
    pause
    exit /b 1
)

echo.
echo [3/3] 애플리케이션 시작 (개발모드 - H2 DB)...
echo.
echo   접속 URL    : http://localhost:8080/shinwoo
echo   H2 콘솔     : http://localhost:8080/shinwoo/h2-console
echo   관리자 계정 : admin / admin1234!
echo   테스트 계정 : testuser / test1234!
echo.
call mvn spring-boot:run -Dspring-boot.run.profiles=dev

pause
