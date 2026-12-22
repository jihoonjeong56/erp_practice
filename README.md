# ERP Practice
 
Spring Boot + React 기반 소규모 제조업 ERP 시스템 포트폴리오
 
---
 
## 프로젝트 정보
 
| 항목       | 내용                               |
| ---------- | ---------------------------------- |
| 목적       | 백엔드 개발자 취업 포트폴리오      |
| 개발 방식  | 1인 개발                           |
| 개발 기간  | 2026.06 ~ 2026.09(중단), 2026.10 ~ |
| API 테스트 | Chrome Talend API Tester           |
 
---
 
## 핵심 구현
 
| 주제        | 문제                          | 해결                                | 결과                                  |
| ----------- | ----------------------------- | ----------------------------------- | ------------------------------------- |
| 재고 동시성 | 동시 출고 시 갱신 손실        | 비관적 락(PESSIMISTIC_WRITE)        | 100건 동시 출고 후 재고 0, 이력 100건 |
| N+1 해결    | 직원 목록 조회 시 추가 쿼리   | fetch join, QueryDSL 페이징         | 쿼리 17회에서 1회로 감소              |
| 직원 검색   | 조건이 많은 동적 검색, 페이징 | QueryDSL 동적 쿼리, count 쿼리 분리 | 키워드, 부서, 직급, 상태 조합 검색    |
 
### 재고 동시성 제어
 
재고 행에 비관적 락을 걸고, 재고 변경과 입출고 이력 저장을 하나의 트랜잭션으로 처리합니다. 재고가 부족하면 예외가 발생하고 전체가 롤백됩니다.
 
재고 100개에 동시 출고 100건을 실행한 비교 결과입니다.
 
| 구분      | 최종 재고       | 입출고 이력 |
| --------- | --------------- | ----------- |
| 락 없음   | 89 (정상이면 0) | -           |
| 비관적 락 | 0               | 100건       |
 
락이 없으면 예외 없이 갱신이 손실됩니다. 락 없는 비교용 서비스에는 경합 구간을 넓히려고 `Thread.sleep(10)`을 넣었으므로, 89는 실제 손실률이 아니라 문제 원리를 보여주는 값입니다. 테스트는 `StockConcurrencyTest`에 있습니다.
 
### N+1 쿼리 비교
 
샘플 데이터 직원 21명 기준으로 Hibernate Statistics로 측정했습니다. 테스트는 `EmployeeQueryCountTest`에 있습니다.
 
| 방식                         | 쿼리 수 |
| ---------------------------- | ------- |
| N+1 (기본 조회)              | 17회    |
| fetch join                   | 1회     |
| QueryDSL 페이징 (목록+count) | 2회     |
 
N+1은 직원 목록 1회에 서로 다른 부서 9곳, 직급 7곳을 추가 조회해 17회가 발생했습니다.
 
---
 
## 기술 스택
 
### Backend
 
| 기술              | 버전   | 설명                        |
| ----------------- | ------ | --------------------------- |
| Java              | 17     | LTS 버전                    |
| Spring Boot       | 3.5.14 | 메인 프레임워크             |
| Spring Security   | 6.x    | 인증 및 인가                |
| Spring Data JPA   | 3.x    | ORM                         |
| QueryDSL          | 5.0.0  | 동적 쿼리, 검색, 페이징     |
| JWT (jjwt)        | 0.12.3 | 토큰 기반 인증              |
| H2                | -      | 로컬 개발용 인메모리 DB     |
| MySQL             | 8.x    | 운영 DB                     |
| Lombok            | -      | 보일러플레이트 제거         |
| Spring Validation | -      | 입력값 유효성 검사          |
| spring-dotenv     | 4.0.0  | 환경변수 관리               |
| JUnit 5           | -      | 동시성 테스트, 쿼리 수 비교 |
| Gradle            | 8.x    | 빌드 도구                   |
 
### Frontend
 
| 기술             | 버전 | 설명              |
| ---------------- | ---- | ----------------- |
| React            | 18.x | UI 프레임워크     |
| TypeScript       | 5.x  | 타입 안전성       |
| Vite             | 5.x  | 빌드 도구         |
| Tailwind CSS     | 4.x  | 스타일링          |
| Zustand          | -    | 전역 상태 관리    |
| Axios            | -    | HTTP 통신         |
| React Router DOM | -    | 클라이언트 라우팅 |
| Heroicons        | -    | 아이콘            |
 
---
 
## 프로젝트 구조
 
```
erp_practice/
├── erp/                # Spring Boot 백엔드 (8080)
│   └── src/main/java/com/example/erp
│       ├── common/     # 설정, 예외 처리, 응답 포맷, JWT
│       └── domain/     # 도메인별 기능
│           ├── user/
│           ├── department/
│           ├── position/
│           ├── employee/
│           ├── code/
│           ├── item/
│           ├── stock/
│           └── dashboard/
└── erp-front/          # React 프론트엔드 (5173)
    └── src/
        ├── api/        # API 호출 함수
        ├── components/ # 공통 컴포넌트
        ├── pages/      # 페이지 컴포넌트
        ├── router/     # 라우팅 설정
        ├── store/      # 전역 상태
        ├── types/      # TypeScript 타입
        └── utils/      # 공통 유틸
```
 
---
 
## 실행 방법
 
```bash
# 백엔드
cd erp
./gradlew bootRun
 
# 프론트엔드
cd erp-front
npm run dev
```
 
### 환경변수 설정 (`erp/.env`)
 
```
JWT_SECRET=your-secret-key-here
JWT_EXPIRATION=86400000
```
 
### 프로파일
 
| 프로파일 | DB          | 용도                              |
| -------- | ----------- | --------------------------------- |
| local    | H2 인메모리 | 로컬 개발 (샘플 데이터 자동 입력) |
| dev      | MySQL       | 개발 서버                         |
 
H2는 서버를 재시작하면 데이터가 초기화되므로 재시작 후 다시 로그인해야 합니다.
 
---
 
## 테스트 계정
 
| username  | password    | role    | status   |
| --------- | ----------- | ------- | -------- |
| admin     | password123 | ADMIN   | ACTIVE   |
| manager01 | password123 | MANAGER | ACTIVE   |
| user01    | password123 | USER    | ACTIVE   |
| user02    | password123 | USER    | ACTIVE   |
| user03    | password123 | USER    | INACTIVE |
 
---
 
## 구현된 기능
 
### 공통 기반
 
- 공통 응답 포맷 (success, code, message, data)
- 에러 코드 관리 (ErrorCode enum), 전역 예외 처리 (GlobalExceptionHandler)
- JPA Auditing (BaseTimeEntity)
- JWT 인증 필터, Spring Security 설정 (Stateless), CORS 설정
- 환경변수 관리 (.env)
 
### 인증 / 회원
 
- 회원가입, 로그인 (JWT 발급), 내 정보 조회
- BCrypt 비밀번호 암호화
- 역할 정의 (ADMIN / MANAGER / USER)와 토큰 포함
- OAuth2 대비 email / provider / providerId 필드 설계
 
### 조직 / 인사
 
- 부서: 등록 (최상위 / 하위), 수정, 삭제, 전체 목록, 트리 구조 조회 (셀프 조인), 하위 부서가 있으면 삭제 불가
- 직급: 등록, 수정, 삭제, 조회
- 직원: 등록, 수정, 삭제, 조회
- 직원 검색: 키워드, 부서, 직급, 상태 필터와 페이징 (QueryDSL)
 
### 공통 코드
 
- 코드 그룹 등록 / 수정 / 조회
- 공통 코드 등록 / 수정 / 삭제 / 조회
- Cacheable 캐시 적용
 
### 재고 / 자재
 
- 품목 등록 / 수정 (등록 시 재고 0으로 자동 생성, 삭제 대신 미사용 처리)
- 재고 목록 조회 (안전재고 미달 확인)
- 입고 / 출고 처리와 이력 조회
- 비관적 락 기반 동시성 처리
 
### 대시보드
 
- 직원 현황 등 통계 조회
 
### 프론트엔드
 
- 로그인 / 회원가입
- 공통 레이아웃 (사이드바 + 헤더), JWT 자동 주입 (Axios 인터셉터), Private Route
- 대시보드, 부서, 직급, 직원(서버 검색, 페이지 이동), 재고(입출고, 이력) 페이지
 
---
 
## 개발 예정
 
### ERP 모듈
 
- 발주 / 구매: 발주 등록, 상태 머신 (DRAFT → PENDING → APPROVED → COMPLETED), 승인 플로우, 입고 시 재고 연동
- 역할별 접근 제어: 발주 승인은 MANAGER 이상, 인사 정보 관리는 ADMIN 등 엔드포인트별 권한 적용
- 직원 엑셀 다운로드 (Apache POI)
- 생산 지시: 작업 지시 등록, BOM 관리, 공정 추적
 
### 고도화
 
- Swagger(OpenAPI) 문서화
- Notion 연동 (선택): 발주 승인과 완료 기록, 안전재고 미달 리포트
- 실시간 알림 (SSE / WebSocket)
- Redis 캐시, JWT 블랙리스트 (로그아웃 처리)
- OAuth2 소셜 로그인
 
### DevOps
 
- Docker 컨테이너화
- GitHub Actions CI/CD
- AWS EC2 + RDS 배포
 
---
 
## API 명세
 
모든 API는 `/api/auth/**`를 제외하고 `Authorization: Bearer {accessToken}` 헤더가 필요합니다. 날짜(`hireDate`, `leaveDate`)는 `2025-01-02T09:00:00` 형식입니다.
 
### 인증
 
| Method | URI              | 설명         | 인증   |
| ------ | ---------------- | ------------ | ------ |
| POST   | /api/auth/signup | 회원가입     | 불필요 |
| POST   | /api/auth/login  | 로그인       | 불필요 |
| GET    | /api/auth/me     | 내 정보 조회 | 필요   |
 
### 부서
 
| Method | URI                   | 설명      |
| ------ | --------------------- | --------- |
| POST   | /api/departments      | 부서 등록 |
| PUT    | /api/departments/{id} | 부서 수정 |
| DELETE | /api/departments/{id} | 부서 삭제 |
| GET    | /api/departments      | 전체 목록 |
| GET    | /api/departments/{id} | 단건 조회 |
| GET    | /api/departments/tree | 트리 구조 |
 
### 직급
 
| Method | URI                 | 설명      |
| ------ | ------------------- | --------- |
| POST   | /api/positions      | 직급 등록 |
| GET    | /api/positions      | 목록 조회 |
| GET    | /api/positions/{id} | 단건 조회 |
| PUT    | /api/positions/{id} | 직급 수정 |
| DELETE | /api/positions/{id} | 직급 삭제 |
 
### 직원
 
| Method | URI                   | 설명          |
| ------ | --------------------- | ------------- |
| POST   | /api/employees        | 직원 등록     |
| GET    | /api/employees        | 전체 목록     |
| GET    | /api/employees/search | 검색 + 페이징 |
| GET    | /api/employees/{id}   | 단건 조회     |
| PUT    | /api/employees/{id}   | 직원 수정     |
| DELETE | /api/employees/{id}   | 직원 삭제     |
 
검색 파라미터는 모두 선택값이며 `page`는 0부터 시작합니다.
 
```
GET /api/employees/search?keyword=EMP2021&deptId=3&positionId=4&status=ACTIVE&page=0&size=10
```
 
```json
// 응답 data
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 21,
  "totalPages": 3
}
```
 
### 공통 코드
 
| Method | URI                                      | 설명                |
| ------ | ---------------------------------------- | ------------------- |
| POST   | /api/codes/groups                        | 코드 그룹 등록      |
| GET    | /api/codes/groups                        | 코드 그룹 전체 조회 |
| GET    | /api/codes/groups/{groupCode}            | 코드 그룹 단건 조회 |
| PUT    | /api/codes/groups/{groupCode}            | 코드 그룹 수정      |
| POST   | /api/codes/groups/{groupCode}/codes      | 코드 값 등록        |
| GET    | /api/codes/groups/{groupCode}/codes      | 코드 값 목록 조회   |
| PUT    | /api/codes/groups/{groupCode}/codes/{id} | 코드 값 수정        |
| DELETE | /api/codes/groups/{groupCode}/codes/{id} | 코드 값 삭제        |
 
### 품목
 
| Method | URI             | 설명                             |
| ------ | --------------- | -------------------------------- |
| POST   | /api/items      | 품목 등록 (재고 0으로 자동 생성) |
| GET    | /api/items      | 품목 목록                        |
| GET    | /api/items/{id} | 단건 조회                        |
| PUT    | /api/items/{id} | 품목 수정 (미사용 처리 포함)     |
 
### 재고
 
| Method | URI                            | 설명        |
| ------ | ------------------------------ | ----------- |
| GET    | /api/stocks                    | 재고 목록   |
| GET    | /api/stocks/{itemId}/histories | 입출고 이력 |
| POST   | /api/stocks/{itemId}/in        | 입고        |
| POST   | /api/stocks/{itemId}/out       | 출고        |
 
재고가 부족한 출고 요청은 오류 응답을 반환하고 수량과 이력이 모두 롤백됩니다.
 
### 대시보드
 
| Method | URI                  | 설명      |
| ------ | -------------------- | --------- |
| GET    | /api/dashboard/stats | 통계 조회 |
 