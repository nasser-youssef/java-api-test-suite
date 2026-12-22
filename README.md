# Java API test suite

![Java](https://img.shields.io/badge/Java_21-0D1117?style=flat-square&logo=openjdk&logoColor=00E5FF) ![JUnit](https://img.shields.io/badge/JUnit_5-0D1117?style=flat-square&logo=junit5&logoColor=00E5FF) ![REST](https://img.shields.io/badge/REST_API-0D1117?style=flat-square) ![tests](https://img.shields.io/badge/tests-7_passed-0D1117?style=flat-square)

REST API tests written in **Java 21** with **JUnit 5** and **Jackson**, run against a live public API. No mocking, no recorded fixtures: every assertion made a real HTTP request.

- Target: `https://jsonplaceholder.typicode.com`
- Stack: Java 21, JUnit 5.11.3, Jackson 2.18.2, `java.net.http.HttpClient` (no HTTP library needed)
- Run on: 22 December 2026
- Result: **7 tests, 7 passed, 0 failed, 2,136 ms**

## What the tests check

| Test | What it proves |
| --- | --- |
| listing posts returns 200 and a JSON body | the endpoint answers, and the content type is what the client expects |
| the list honours the requested limit | `?_limit=` is respected (10 returns 10, 3 returns 3) |
| every post in the list carries the fields the client relies on | no null titles, positive ids, positive user ids across the whole list |
| a single post comes back with the id that was asked for | the resource identifies itself correctly |
| an id that does not exist returns 404 | the error path is a real 404, not a 200 with an empty body |
| creating a post echoes the payload back with a new id | the write path returns 201 and the fields it was given |
| a response arrives well inside the agreed budget | a single read stays under 2,000 ms |

## How the code is organised

```
src/main/java/com/nasseryoussef/qa/api/
  ApiClient.java   the JDK HTTP client with base URL, timeouts and headers in one place
  Post.java        the post record, mapped with Jackson
  PostApi.java     typed calls: rawList, rawGet, rawCreate, list, get, parse
src/test/java/com/nasseryoussef/qa/api/
  PostsApiTest.java  the seven tests
```

The tests never build JSON by hand or parse it with string splitting. `PostApi` owns the mapping, so a contract change shows up as one failing test with a clear message instead of a broken assertion somewhere else.

## Run it

With Maven, which is what CI uses:

```bash
mvn test
```

Without Maven, which is how this run was executed on 22 December 2026 (the sandbox had a JDK but no Maven, so the suite was compiled with `javac` and run with the JUnit console launcher):

```bash
CP="junit-platform-console-standalone-1.11.3.jar:jackson-databind-2.18.2.jar:jackson-core-2.18.2.jar:jackson-annotations-2.18.2.jar"
javac -d out -cp "$CP" $(find src -name '*.java')
java -jar junit-platform-console-standalone-1.11.3.jar execute -cp "out:$CP" --scan-classpath --details=summary
```

Point it at another API with `-Dapi.baseUrl=` (Maven) or `API_BASE_URL=` (environment).

## Limits

- One target, one day. These results describe the demo API on 22 December 2026.
- No authentication: the demo API is open, so the suite does not exercise tokens, roles or permissions.
- The demo API accepts writes without persisting them, so the create test asserts the response contract, not that the record is stored afterwards.
