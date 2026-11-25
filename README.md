<div align="center">
  <img width="160" height="160" alt="서버 캐릭터 3단계" src="images/logo.png" />
  <h1>simple-http-server step3</h1>
  <p><strong>요청 큐와 스레드 A/B 분배</strong></p>
  <p>연결을 큐에 담고 두 작업 스레드(threadA, threadB)가 번갈아 처리하는 HTTP 서버입니다.<br/>
  Java 소켓으로 HTTP 서버를 단계별로 구현하는 수업 과제의 3단계입니다.
  </p>
</div>

## 구현 내용

- `SimpleHttpServer`가 요청 수를 `AtomicLong`으로 세어 짝수 번째는 threadA, 홀수 번째는 threadB의 핸들러에 소켓을 넘깁니다.
- `HttpRequestHandler`는 `LinkedList` 큐(최대 10개)를 `wait()`·`notifyAll()`로 동기화하는 생산자-소비자 구조입니다.
- 응답 본문에 처리한 스레드 이름을 넣어 `<h1>threadA:hello java</h1>` 형태로 보냅니다.
- 포트가 0 이하이면 `IllegalArgumentException`을 던집니다.

## 화면

서버를 띄우고 브라우저에서 확인한 결과입니다. 응답 본문에 처리한 스레드 이름이 들어갑니다. curl로 연달아 3번 요청하면 threadB, threadA, threadB 순서로 응답합니다.

<img alt="threadB 응답" src="images/screen-root.png" />

## Tech Stacks

| 구분 | 기술 스택 |
|---|---|
| **Backend** | ![Java](https://img.shields.io/badge/Java_21-007396?style=flat&logo=openjdk&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white) ![JUnit5](https://img.shields.io/badge/JUnit5-25A162?style=flat&logo=junit5&logoColor=white) ![Lombok](https://img.shields.io/badge/Lombok-BC4521?style=flat) ![Logback](https://img.shields.io/badge/Logback-1D1D1D?style=flat) |

## 디렉터리 구조

`src/main/java/com/nhnacademy/` 아래입니다.

| 경로 | 내용 |
|---|---|
| `App.java` | 서버 시작 |
| `http/SimpleHttpServer.java` | 연결 수락, A/B 분배 |
| `http/HttpRequestHandler.java` | 큐 관리, 응답 쓰기 |

테스트는 `src/test/java`에 있습니다. `SimpleHttpServerConstructorTest`, `SimpleHttpServerTest`, `HttpRequestHandlerQueueTest`.

## 실행 방법

Java 21과 Maven이 필요합니다.

```bash
mvn test
```

`App` 클래스의 `main`을 실행하면 서버가 8080 포트에서 시작합니다.
