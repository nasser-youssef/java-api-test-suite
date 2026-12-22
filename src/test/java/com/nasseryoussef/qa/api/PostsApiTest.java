package com.nasseryoussef.qa.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Contract and behaviour tests for the posts resource of the demo API.
 * Run with: mvn test   (or the plain javac/java path described in the README)
 */
@DisplayName("Posts API")
class PostsApiTest {

    private static PostApi api;

    @BeforeAll
    static void setUp() {
        api = new PostApi(ApiClient.againstDemoApi());
    }

    @Test
    @DisplayName("listing posts returns 200 and a JSON body")
    void listReturnsOk() {
        HttpResponse<String> response = api.rawList(10);
        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").contains("application/json"),
                "content type was " + response.headers().firstValue("Content-Type").orElse("none"));
    }

    @Test
    @DisplayName("the list honours the requested limit")
    void listHonoursLimit() {
        assertEquals(10, api.list(10).size());
        assertEquals(3, api.list(3).size());
    }

    @Test
    @DisplayName("every post in the list carries the fields the client relies on")
    void everyPostIsComplete() {
        List<Post> posts = api.list(10);
        assertFalse(posts.isEmpty(), "the list came back empty");
        for (Post post : posts) {
            assertTrue(post.id() > 0, "post id must be positive");
            assertTrue(post.userId() > 0, "post userId must be positive");
            assertNotNull(post.title(), "title is null for post " + post.id());
            assertFalse(post.title().isBlank(), "title is blank for post " + post.id());
        }
    }

    @Test
    @DisplayName("a single post comes back with the id that was asked for")
    void singlePostMatchesItsId() {
        HttpResponse<String> response = api.rawGet(1);
        assertEquals(200, response.statusCode());
        Post post = api.parse(response.body());
        assertEquals(1, post.id());
        assertFalse(post.body().isBlank());
    }

    @Test
    @DisplayName("an id that does not exist returns 404")
    void missingPostReturnsNotFound() {
        assertEquals(404, api.rawGet(999999).statusCode());
    }

    @Test
    @DisplayName("creating a post echoes the payload back with a new id")
    void createEchoesThePayload() {
        HttpResponse<String> response = api.rawCreate("QA contract check", "created by the java suite", 7);
        assertEquals(201, response.statusCode());
        var created = api.parseMap(response.body());
        assertEquals("QA contract check", created.get("title"));
        assertEquals(7, created.get("userId"));
        assertNotNull(created.get("id"), "the API did not return an id for the created post");
    }

    @Test
    @DisplayName("a response arrives well inside the agreed budget")
    void responseIsFastEnough() {
        long start = System.nanoTime();
        api.rawGet(1);
        long millis = Duration.ofNanos(System.nanoTime() - start).toMillis();
        assertTrue(millis < 2000, "single post took " + millis + " ms, budget is 2000 ms");
    }
}
