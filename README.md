<div align="center">

<img src="docs/images/logo.svg" width="120" alt="MyPetDr 로고" />

# MyPetDr

**우리 아이 진료를 시간 겹침 없이 예약하는 동물병원 예약 서비스**

비어 있는 시간을 눈으로 보고 고르고, 같은 시간에 여러 명이 몰려도 **딱 한 명만 예약**됩니다.

<img src="https://img.shields.io/badge/Java%2025-007396?style=flat-square&logo=openjdk&logoColor=white" alt="Java 25" />
<img src="https://img.shields.io/badge/Spring%20Boot%204-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot 4" />
<img src="https://img.shields.io/badge/Spring%20Data%20JPA-59666C?style=flat-square&logo=hibernate&logoColor=white" alt="Spring Data JPA" />
<img src="https://img.shields.io/badge/Spring%20Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white" alt="Spring Security" />
<img src="https://img.shields.io/badge/MySQL%208-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL 8" />
<img src="https://img.shields.io/badge/Node.js%20Express-5FA04E?style=flat-square&logo=nodedotjs&logoColor=white" alt="Node.js Express" />
<img src="https://img.shields.io/badge/React%2019-20232A?style=flat-square&logo=react&logoColor=61DAFB" alt="React 19" />

<img src="docs/images/demo.gif" width="480" alt="MyPetDr 시연" />

<sub>회원가입 → 로그인 → 반려동물 등록 → 예약 → 중복 예약 거절 → 취소 → 관리자 접수 · 진료 완료 → React 화면</sub>

</div>

<br/>

## 📑 목차

1. [프로젝트 소개](#-프로젝트-소개)
2. [주요 기능](#-주요-기능)
3. [화면](#-화면)
4. [구조](#-구조)
5. [기술적으로 고민한 부분](#-기술적으로-고민한-부분)
6. [API](#-api)
7. [실행 방법](#-실행-방법)
8. [프로젝트 구조](#-프로젝트-구조)

---

## 🐾 프로젝트 소개

| 항목 | 내용 |
| --- | --- |
| 기간 | 2026.12 ~ |
| 인원 | 1명 (개인 프로젝트) |
| 형태 | 스프링 서버 + Node 알림 서버 + React 화면 |

이전 팀 프로젝트 [SafePet](https://github.com/kim-seung-yeon-0/SafePet)에서는 주문 · 결제 · 리뷰를 맡았습니다.
이번에는 **회원가입부터 예약, 관리자, 알림까지 전체 흐름**을 한 프로젝트 안에서 다뤘습니다.

---

## ✨ 주요 기능

| 구분 | 기능 |
| --- | --- |
| 👤 **회원** | 회원가입 · 로그인 · 로그아웃(세션), 비밀번호 BCrypt 암호화 |
| 🐶 **반려동물** | 이름 · 종류 · 생일 등록, 내 반려동물 목록 |
| 📅 **예약** | 수의사별 30분 단위 시간표(09:00 ~ 18:00), 예약 · 내 예약 목록 · 취소 |
| 🔒 **중복 예약 방지** | 같은 수의사의 같은 시간은 여러 명이 동시에 눌러도 한 명만 성공 |
| 🛠 **관리자** | 날짜별 예약 조회, 접수 · 진료 완료 · 오지 않음 · 취소 처리 |
| 🔔 **알림** | 예약이 바뀌면 Node 서버로 REST 요청 (지금은 문자 대신 서버 로그에 기록) |
| ⚛️ **React 화면** | 로그인 · 예약 · 내 예약 목록 |

---

## 🖼 화면

| 회원가입 | 반려동물 등록 |
| :---: | :---: |
| <img src="docs/images/signup.png" width="380" alt="회원가입" /> | <img src="docs/images/pets.png" width="380" alt="반려동물 등록" /> |
| **비어 있는 시간을 골라 예약** | **다른 사람이 먼저 예약하면 거절** |
| <img src="docs/images/reserve.png" width="380" alt="예약하기" /> | <img src="docs/images/reserve-conflict.png" width="380" alt="이미 예약된 시간" /> |
| **내 예약 · 취소** | **관리자 예약 관리** |
| <img src="docs/images/my-reservations.png" width="380" alt="내 예약" /> | <img src="docs/images/admin.png" width="380" alt="관리자 예약 관리" /> |

<details>
<summary><b>React로 만든 예약 화면 보기</b></summary>
<br/>

<img src="docs/images/react.png" width="380" alt="React 예약 화면" />

</details>

---

## 🧩 구조

```mermaid
flowchart LR
    A["기본 화면<br/>HTML · JavaScript"] -->|REST API| S["스프링 서버<br/>:8080"]
    R["React 화면<br/>:5173"] -->|REST API| S
    S -->|JPA| D[("MySQL")]
    S -->|"예약 저장 후 REST 요청"| N["Node 알림 서버<br/>:3001"]
```

**테이블**

```mermaid
erDiagram
    MEMBER ||--o{ PET : "키운다"
    MEMBER ||--o{ RESERVATION : "예약한다"
    PET ||--o{ RESERVATION : "진료받는다"
    VET ||--o{ RESERVATION : "진료한다"
    MEMBER {
        bigint id PK
        varchar email UK
        varchar password
        varchar name
        varchar phone
        varchar role
    }
    PET {
        bigint id PK
        bigint member_id FK
        varchar name
        varchar species
        date birth_date
    }
    VET {
        bigint id PK
        varchar name
        varchar specialty
    }
    RESERVATION {
        bigint id PK
        bigint member_id FK
        bigint pet_id FK
        bigint vet_id FK
        datetime start_time
        varchar status
        varchar symptom
        datetime created_at
        bigint version
    }
```

---

## 💡 기술적으로 고민한 부분

<details open>
<summary><b>1. 같은 시간을 여러 명이 동시에 예약하면?</b></summary>
<br/>

- **문제**: 두 명이 동시에 "비어 있음"을 확인하고 저장하면 같은 시간에 예약이 두 개 생길 수 있습니다.
- **해결**: 예약할 때 수의사 행을 `PESSIMISTIC_WRITE`(비관적 락)로 먼저 잠급니다. 아직 없는 예약은 잠글 수 없어서, 항상 있는 수의사 행을 잠갔습니다. 다음 사람은 앞사람의 저장이 끝난 뒤에 시간을 확인합니다.
- **결과**: 10명이 동시에 예약하는 테스트에서 1명만 성공합니다. ([ReservationConcurrencyTest](src/test/java/com/example/vetreservation/reservation/ReservationConcurrencyTest.java))

</details>

<details>
<summary><b>2. 알림 서버가 꺼져 있으면 예약도 실패할까?</b></summary>
<br/>

- **문제**: 예약 저장 중에 알림을 보내면, 알림 서버가 느리거나 꺼졌을 때 예약까지 실패합니다. 반대로 예약은 취소됐는데 알림만 갈 수도 있습니다.
- **해결**: `@TransactionalEventListener`로 **DB 저장이 확정된 뒤에만** 알림을 보냅니다. 연결과 응답은 각각 2초까지만 기다리고, 실패하면 로그만 남깁니다.
- **결과**: 알림이 실패해도 예약은 그대로 유지됩니다.

</details>

<details>
<summary><b>3. 진료가 끝난 예약을 취소할 수 있으면?</b></summary>
<br/>

- **문제**: 상태를 마음대로 바꿀 수 있으면 "진료 완료 → 취소" 같은 잘못된 변경이 생깁니다.
- **해결**: 바꿀 수 있는 순서를 `ReservationStatus` 한 곳에 모았습니다. 회원 취소와 관리자 처리 모두 같은 규칙을 지납니다.
- 두 명이 같은 예약을 동시에 고치는 경우는 `@Version`(낙관적 락)으로 알아챕니다.

```mermaid
stateDiagram-v2
    state "예약됨" as RESERVED
    state "접수함" as CHECKED_IN
    state "진료 완료" as COMPLETED
    state "취소됨" as CANCELED
    state "오지 않음" as NO_SHOW
    [*] --> RESERVED
    RESERVED --> CHECKED_IN
    RESERVED --> CANCELED
    RESERVED --> NO_SHOW
    CHECKED_IN --> COMPLETED
```

</details>

---

## 🔗 API

| 메서드 | 주소 | 설명 | 권한 |
| --- | --- | --- | --- |
| POST | `/api/members` | 회원가입 | 누구나 |
| GET | `/api/members/me` | 내 정보 | 로그인 |
| POST | `/api/login` · `/api/logout` | 로그인 · 로그아웃 | 누구나 |
| GET | `/api/vets` | 수의사 목록 | 누구나 |
| GET | `/api/vets/{vetId}/slots?date=` | 하루 예약 시간표 | 누구나 |
| GET · POST | `/api/pets` | 내 반려동물 목록 · 등록 | 로그인 |
| POST | `/api/reservations` | 예약하기 | 로그인 |
| GET | `/api/reservations/me` | 내 예약 목록 | 로그인 |
| PATCH | `/api/reservations/{id}/cancel` | 내 예약 취소 | 로그인 |
| GET | `/api/admin/reservations?date=` | 날짜별 전체 예약 | 관리자 |
| PATCH | `/api/admin/reservations/{id}/status` | 예약 상태 변경 | 관리자 |

---

## ▶ 실행 방법

**필요한 것**: JDK 25, MySQL 8, Node.js

1. 프로젝트 루트에 `application-local.properties` 파일을 만들고 비밀번호를 적습니다. 이 파일은 GitHub에 올라가지 않습니다.

   ```properties
   spring.datasource.password=DB 비밀번호
   app.admin.password=관리자 비밀번호
   ```

2. 스프링 서버를 켭니다. 데이터베이스와 테이블은 자동으로 만들어집니다. → http://localhost:8080

   ```bash
   ./gradlew bootRun
   ```

3. 알림 서버를 켭니다. 켜지 않아도 예약은 됩니다.

   ```bash
   cd notification-server
   npm install
   npm start
   ```

4. React 화면을 켭니다. → http://localhost:5173

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

관리자 이메일은 `admin@vet.com`이고, 비밀번호는 1번에서 적은 값입니다.

**테스트**

```bash
./gradlew test                          # 스프링 (메모리 DB 사용)
cd notification-server && npm test      # 알림 서버
```

---

## 📁 프로젝트 구조

```
├── src/main/java/com/example/vetreservation
│   ├── admin          # 관리자 예약 관리
│   ├── auth           # 로그인한 회원 정보
│   ├── common         # 공통 오류 처리
│   ├── config         # Spring Security 설정
│   ├── member         # 회원가입 · 내 정보
│   ├── notification   # 알림 서버로 REST 요청
│   ├── pet            # 반려동물
│   ├── reservation    # 예약 · 시간표 · 상태
│   └── vet            # 수의사
├── src/main/resources/static   # 기본 화면 (HTML · JavaScript)
├── notification-server         # Node 알림 서버 (Express)
└── frontend                    # React 화면 (Vite)
```
