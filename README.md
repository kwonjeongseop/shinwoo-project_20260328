# 대한법률구조공단 신우회 홈페이지

> Spring Boot 3.2 + Thymeleaf + Spring Security + JPA

---

## 💻 현재 컴퓨터 환경

| 항목 | 값 |
|------|-----|
| 컴퓨터명 | WIN-8JBFI4M8NP7 |
| 사용자 | kwonh |
| JAVA_HOME | `C:\Program Files\Java\jdk-17` |
| MAVEN_HOME | `C:\Program Files\apache-maven-3.9.9` |
| CATALINA_HOME | `C:\apache-tomcat-9.0.102` |
| ORACLE_HOME | `C:\oracle\app\oracle\19.0.0.0\db_1` |
| ORACLE_SID | `ORCL` |
| Oracle JDBC | `ojdbc8.jar` (19c) |
| Oracle HOST | `WIN-8JBFI4M8NP7:1521` |

---

## 📁 프로젝트 구조

```
shinwoo_project/
├── pom.xml                          # Maven 의존성
├── start-dev.bat                    # 개발 서버 실행 (H2 DB)
├── start-prod.bat                   # 운영 서버 실행 (Oracle DB)
├── README.md
└── src/main/
    ├── java/kr/or/klac/shinwoo/
    │   ├── ShinwooApplication.java
    │   ├── controller/
    │   │   ├── MainController       # 메인, 소개 페이지
    │   │   ├── MemberController     # 로그인, 회원가입, 마이페이지
    │   │   ├── BoardController      # 게시판 CRUD
    │   │   └── AdminController      # 관리자 기능
    │   ├── service/
    │   ├── repository/
    │   ├── entity/
    │   ├── dto/
    │   ├── config/                  # Security, JPA 설정
    │   └── security/                # CustomUserDetailsService
    └── resources/
        ├── application.yml          # dev / prod 프로파일
        ├── data.sql                 # 초기 샘플 데이터
        ├── templates/               # Thymeleaf 템플릿
        │   ├── fragments/layout.html
        │   ├── main.html
        │   ├── member/  (login, join, mypage)
        │   ├── board/   (list, detail, write)
        │   └── admin/   (dashboard, member-list, member-pending, member-detail)
        └── static/
            ├── css/main.css
            ├── css/admin.css
            └── js/main.js
```

---

## 🚀 실행 방법

### ① 개발 모드 (H2 인메모리 DB — 바로 실행 가능)

```cmd
C:\Users\kwonh\Downloads\shinwoo_project> start-dev.bat
```

또는 직접 명령:
```cmd
cd C:\Users\kwonh\Downloads\shinwoo_project
mvn clean spring-boot:run -Dspring-boot.run.profiles=dev
```

### ② IntelliJ IDEA 실행

1. File → Open → `C:\Users\kwonh\Downloads\shinwoo_project`
2. Maven 임포트 허용
3. `ShinwooApplication.java` 우클릭 → Run
4. Edit Configurations → VM options: `-Dspring.profiles.active=dev`

---

## 🌐 접속 URL

| 페이지 | URL |
|--------|-----|
| 메인 | http://localhost:8080/shinwoo |
| 로그인 | http://localhost:8080/shinwoo/member/login |
| 회원가입 | http://localhost:8080/shinwoo/member/join |
| 관리자 | http://localhost:8080/shinwoo/admin |
| H2 콘솔 | http://localhost:8080/shinwoo/h2-console |
| 공지사항 | http://localhost:8080/shinwoo/board/notice |
| 자유게시판 | http://localhost:8080/shinwoo/board/free |
| Q&A | http://localhost:8080/shinwoo/board/qna |

### H2 콘솔 접속 정보
- JDBC URL: `jdbc:h2:mem:shinwoodb`
- User Name: `sa`
- Password: (공백)

---

## 🔑 초기 계정

| 구분 | 아이디 | 비밀번호 |
|------|--------|---------|
| 관리자 | `admin` | `admin1234!` |
| 테스트 회원 | `testuser` | `test1234!` |

---

## 🗄️ Oracle DB 전환 방법 (운영)

### 1단계 — Oracle 계정 생성
```sql
-- SQL*Plus 또는 SQL Developer 접속
-- SID: ORCL, HOST: WIN-8JBFI4M8NP7, PORT: 1521

CREATE USER shinwoo IDENTIFIED BY shinwoo123;
GRANT CONNECT, RESOURCE, DBA TO shinwoo;
```

### 2단계 — pom.xml Oracle 의존성 활성화
```xml
<!-- 주석 해제 (H2 의존성은 주석 처리) -->
<dependency>
    <groupId>com.oracle.database.jdbc</groupId>
    <artifactId>ojdbc8</artifactId>
    <version>19.0.0.0</version>
</dependency>
```

### 3단계 — application.yml 프로파일 전환
```yaml
spring:
  profiles:
    active: prod   # dev → prod 변경
```

### 4단계 — start-prod.bat 실행 (ojdbc8 자동 설치 + 서버 시작)
```cmd
C:\Users\kwonh\Downloads\shinwoo_project> start-prod.bat
```

> start-prod.bat 내부에서 아래 명령을 자동 실행합니다:
> ```
> mvn install:install-file
>   -Dfile="C:\oracle\app\oracle\19.0.0.0\db_1\jdbc\lib\ojdbc8.jar"
>   -DgroupId=com.oracle.database.jdbc -DartifactId=ojdbc8
>   -Dversion=19.0.0.0 -Dpackaging=jar
> ```

---

## 🏗️ Tomcat 독립 배포 (C:\apache-tomcat-9.0.102)

```cmd
:: 1. WAR 파일 빌드
mvn clean package -DskipTests

:: 2. Tomcat webapps에 복사
copy target\shinwoo.war C:\apache-tomcat-9.0.102\webapps\

:: 3. Tomcat 시작
C:\apache-tomcat-9.0.102\bin\startup.bat
```

접속: http://localhost:8080/shinwoo

---

## 🔧 기능 요약

| 기능 | 설명 |
|------|------|
| 회원가입 | 아이디/이메일 중복확인(AJAX), 관리자 승인 후 활성화 |
| 로그인/보안 | BCrypt 암호화, 승인 대기 시 접근 차단 |
| 게시판 3종 | 공지사항·자유게시판·Q&A (목록/검색/페이징/CRUD) |
| 관리자 페이지 | 대시보드, 회원 목록·검색·승인·비활성화 |
| 마이페이지 | 개인정보 수정, 비밀번호 변경 |
