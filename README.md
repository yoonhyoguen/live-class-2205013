# YNC Live Class

실시간 수업 Q&A · 투표 시스템 (2205013). 현재 W1(L1~L7)까지 구현.

## 실행

1. Docker Desktop을 켠다.
2. `docker compose up -d` (PostgreSQL 16, 5433 포트)
3. `application-secret.example.yaml`을 `application-secret.yaml`로 복사하고 강사 계정을 적는다.
4. JDK 17 이상에서 `./gradlew bootRun`
5. 강사: http://localhost:8090/instructor · 학생: http://localhost:8090/join

휴대폰은 같은 Wi-Fi에서 강사 화면에 표시된 주소로 접속한다. Windows 방화벽에서 8090 포트를 허용해야 한다.
표시된 IP가 다르면 `app.public-url`에 `http://IP:8090`을 적는다.

## 토픽 · 이벤트

| 토픽 | type | 내용 |
|---|---|---|
| /topic/sessions/{code}/questions | CREATED · UPVOTED · ANSWERED · HIDDEN | 질문의 바뀐 뒤 전체 값 (HIDDEN은 내용 제외) |
| /topic/sessions/{code}/status | PARTICIPANTS | 참여자 수 |

`revision`은 질문이 바뀔 때마다 1씩 커진다. 방송 순서가 뒤바뀌면 작은 번호를 버린다.

## 동시성 테스트

`node tools/load-test.mjs 참여코드`

## 알려진 한계

- localStorage를 지우면 새 참여자가 되어 다시 공감할 수 있다.
- 내장 브로커를 쓰므로 서버를 2대로 늘리면 방송이 공유되지 않는다.
- 금칙어 필터는 단순 포함 검사라 변형 표현은 막지 못한다.
