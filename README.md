# MyPetDr

동물병원 진료 예약 서비스 (개인 프로젝트)

## 주요 기능

- 회원가입, 로그인 (비밀번호 BCrypt 저장, 세션, CSRF 방어)
- 반려동물 등록
- 수의사별 30분 단위 예약, 취소
- 같은 시간에 여러 명이 예약해도 한 명만 성공 (DB 비관적 락)
- 관리자 예약 상태 관리 (접수, 완료, 노쇼, 취소)
- 예약이 바뀌면 Node 알림 서버로 REST 요청 (지금은 문자 대신 서버 화면에 기록)
- React로 만든 예약 화면

## 사용 기술

- 서버: Java 25, Spring Boot 4.1, Spring Data JPA, Spring Security, MySQL 8
- 알림 서버: Node.js, Express
- 화면: HTML/JavaScript, React(Vite)

## 실행 방법

1. 프로젝트 루트에 `application-local.properties` 파일을 만들고 비밀번호를 적는다.

   ```properties
   spring.datasource.password=DB 비밀번호
   app.admin.password=관리자 비밀번호
   ```

2. 스프링 서버: `.\gradlew.bat bootRun` → http://localhost:8080
3. 알림 서버: `cd notification-server`, `npm install`, `npm start`
4. React 화면: `cd frontend`, `npm install`, `npm run dev` → http://localhost:5173

## 테스트

- 스프링: `.\gradlew.bat test`
- 알림 서버: `cd notification-server`, `npm test`
