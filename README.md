# YNC Live Class

실시간 수업 Q&A · 투표 시스템 (2205013). L1~L7, P1~P4, S1, R1 구현 (R2 도전 과제는 미구현).

## 실행

1. Docker Desktop을 켠다.
2. `docker compose up -d` (PostgreSQL 16, 5433 포트)
3. `application-secret.example.yaml`을 `application-secret.yaml`로 복사하고 강사 계정을 적는다.
4. JDK 17 이상에서 `./gradlew bootRun`
5. 강사: http://localhost:8090/instructor · 학생: http://localhost:8090/join

외부 CDN 없이 동작한다 (stompjs, Chart.js 모두 프로젝트에 포함). 인터넷이 안 되는 교실 Wi-Fi에서도 시연 가능.

휴대폰은 같은 Wi-Fi에서 강사 화면에 표시된 주소로 접속한다. Windows 방화벽에서 8090 포트를 허용해야 한다.
표시된 IP가 다르면 `app.public-url`에 `http://IP:8090`을 적는다.

## 과제 외 추가 기능

- **답변 작성**: 강사가 질문 옆 `답변`을 누르고 글로 답한다 (500자). 학생 화면에 질문 아래로 바로 뜬다.
  질문 목록은 방송마다 다시 그려지므로 입력창은 목록 밖에 따로 둬서, 쓰는 도중 공감이 들어와도 글이 지워지지 않는다.
  `OPEN`일 때만 바뀌는 UPDATE 한 번으로 저장해서 두 번 답변하면 409.
- **실시간 접속자 수**: `참여`(들어온 적 있는 사람)와 별개로 `접속`(지금 화면을 열어 둔 학생)을 보여준다.
  학생이 status 토픽을 구독할 때 참여자 ID를 같이 보내고, 서버가 그 수업의 참여자인지 확인한 뒤 센다.
  강사 화면, 가짜 ID, 다른 수업 ID는 세지 않고 같은 학생의 탭 여러 개는 1명이다.
  시간 제한으로 세지 않고 연결 기준이라 켜 둔 화면은 계속 유지된다. 화면이 꺼지거나 Wi-Fi가 끊긴 연결은 하트비트로 약 80초 안에 빠지고,
  서버를 다시 켜도 브라우저가 자동으로 재연결하면서 다시 채워진다.

## 토픽 · 이벤트

| 토픽 | type | 내용 |
|---|---|---|
| /topic/sessions/{code}/questions | CREATED · UPVOTED · ANSWERED · HIDDEN | 질문의 바뀐 뒤 전체 값, 답변 글 포함 (HIDDEN은 내용 · 답변 제외) |
| /topic/sessions/{code}/polls | OPENED · RESULT · CLOSED | 투표와 선택지별 득표 전체 |
| /topic/sessions/{code}/status | PARTICIPANTS · ONLINE · SESSION_CLOSED | 참여자 수 · 지금 접속자 수 · 수업 종료 |

모든 방송은 커밋된 뒤에만 나간다. 클라이언트는 구독만 할 수 있다.
`revision`은 질문이나 투표가 바뀔 때마다 1씩 커진다. 방송 순서가 뒤바뀌면 작은 번호를 버린다. 접속자 수도 같은 방식으로 `version`을 붙인다.

## 동시성 테스트

`node tools/load-test.mjs 참여코드`

| 방식 | 30명 동시 공감 결과 |
|---|---|
| 틀린 방식 (읽고 +1 하고 save), 5회 | 3 · 5 · 4 · 4 · 3 |
| 고친 방식 (ON CONFLICT + UPDATE upvotes + 1), 3회 | 30 · 30 · 30 |

같은 참여자가 동시에 10번 누르면 1번만 저장되고 나머지는 409.

## 익명 운영 원칙

- [x] 1. 참여 화면에 실명 · 학번을 쓰지 않도록 안내
- [x] 2. 질문 입력창에 개인정보를 쓰지 않도록 안내
- [x] 3. 강사가 질문을 즉시 숨김
- [x] 4. 금칙어 필터 (application.yaml의 app.banned-words)
- [x] 5. 참여자 ID는 본인에게만 전달, 방송 · 목록에는 없음
- [x] 6. 숨긴 질문은 삭제하지 않고 강사만 열람
- [x] 7. 종료 후 30일이 지난 수업은 매일 04시에 자동 삭제 (서버가 켜져 있을 때)
- [x] 8. 리포트는 집계만 표시

## 알려진 한계

- localStorage를 지우면 새 참여자가 되어 다시 공감할 수 있다.
- 내장 브로커를 쓰므로 서버를 2대로 늘리면 방송과 접속자 수가 공유되지 않는다.
- 금칙어 필터는 단순 포함 검사라 변형 표현은 막지 못한다.
- 내장 스케줄러라 04시에 서버가 꺼져 있으면 그날 삭제는 건너뛴다.
- 같은 질문을 닉네임만 바꿔 다시 참여해서 올리는 도배는 막지 못한다.
- 종료된 수업은 다시 열 수 없다.
- 답변은 한 번 등록하면 고칠 수 없다.

## 버그와 수정 사례

AI가 틀려서 고친 사례는 [docs/prompt-log.md](docs/prompt-log.md).

짝 세션 상호 테스트: 제출 시점까지 진행하지 못했다. 대신 혼자 한 점검(창 여러 개, tools/load-test.mjs, 휴대폰 크기 화면)에서 찾은 문제를 프롬프트 로그 #2 · #4 · #6 · #7에 적었다.

## 화면 캡처

강사 라이브 화면

![강사 화면](docs/screens/instructor.jpg)

학생 화면 (휴대폰 크기)

<img src="docs/screens/student.jpg" width="320" alt="학생 화면">

수업 리포트

![리포트](docs/screens/report.jpg)
