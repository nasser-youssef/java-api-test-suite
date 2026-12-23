# Java API test suite

![Java](https://img.shields.io/badge/Java_21-0D1117?style=flat-square&logo=openjdk&logoColor=00E5FF) ![JUnit](https://img.shields.io/badge/JUnit_5-0D1117?style=flat-square&logo=junit5&logoColor=00E5FF) ![REST](https://img.shields.io/badge/REST_API-0D1117?style=flat-square) ![tests](https://img.shields.io/badge/tests-54_passed-0D1117?style=flat-square)

REST API tests written in **Java 21** with **JUnit 5** and **Jackson**, run against a live public API. No mocking, no recorded fixtures: every assertion made a real HTTP request.

- Target: `https://jsonplaceholder.typicode.com`
- Stack: Java 21, JUnit 5.11.3, Jackson 2.18.2, `java.net.http.HttpClient` (no HTTP library needed)
- Run on: 23 December 2026
- Result: **54 tests, 54 passed, 0 failed, 9.9 s** wall clock, two consecutive runs

## What the tests check

| Suite | Tests | What it proves |
| --- | --- | --- |
| `PostsApiTest` | 10 | list contract, UTF-8 content type, `_limit`, required fields, single read, 404, create echoes the payload with a new id, filter by user, nested comments, empty result is `[]` |
| `CommentsApiTest` | 5 | limit, every email syntactically valid, filter by post, nested route and filter agree, 404 |
| `AlbumsApiTest` | 4 | complete album records, an album's 50 photos all belong to it, filter by user, 404 |
| `PhotosApiTest` | 4 | limit, both image URLs usable and different, filter by album, 404 |
| `TodosApiTest` | 4 | completed and open items partition the 200 todos (90 + 110), filter by user, titles present, 404 |
| `UsersApiTest` | 6 | ten users, nested address with in-range coordinates, nested company, unique usernames, websites are bare hosts, 404 |
| `ContractTest` | 6 | the exact field set of all six resources, checked field by field |
| `ErrorHandlingTest` | 9 | 404 across all six resources, JSON (not HTML) error body, non-numeric id, and the demo API's write behaviour |
| `PaginationTest` | 3 | `X-Total-Count` header, page two does not overlap page one, a page past the end is `[]` |
| `PerformanceTest` | 3 | single read under 800 ms, 20 sequential reads p95 under 1,000 ms, 10 concurrent reads all 200 |

## How the code is organised

```
src/main/java/com/nasseryoussef/qa/api/
  ApiClient.java      the JDK HTTP client: base URL, timeouts, headers, GET/POST/DELETE
  DemoApi.java        one entry point per resource: posts(), comments(), albums(), photos(), todos(), users()
  ResourceApi.java    typed access to one resource: rawList, list, rawGet, get, rawPost, parse, parseSubList
  Post, Comment, Album, Photo, Todo, User, Address, Company   the response models, mapped by Jackson
src/test/java/com/nasseryoussef/qa/api/
  the ten suites listed above
```

The tests never build JSON by hand or parse it with string splitting. `ResourceApi` owns the mapping, so a contract change shows up as one failing test with a clear message instead of a broken assertion somewhere else.

## Run it

With Maven, which is what CI uses:

```bash
mvn test
```

Without Maven, with the JDK alone (JUnit and Jackson jars on the classpath):

```bash
javac -d out $(find src -name '*.java')
java -jar junit-platform-console-standalone.jar --class-path out --scan-class-path
```

Point the suite at another API with `-Dapi.baseUrl=` or `API_BASE_URL`; the resources and the field assertions are the demo API's, so a different target needs its own models.

## Notes

- The demo API echoes writes instead of applying them: a `POST` returns `201` with a new id and a `DELETE` returns `200`, but nothing persists. `ErrorHandlingTest` asserts exactly that, so the limitation is documented as a test rather than left as a surprise.
- `ContractTest` compares field sets exactly. That is deliberate: a field added to the payload should fail the suite until the client models are updated.
- Latency guards are coarse by design. They catch a slow endpoint or a connection rebuilt on every call, not a load problem; the k6 suite covers load.
