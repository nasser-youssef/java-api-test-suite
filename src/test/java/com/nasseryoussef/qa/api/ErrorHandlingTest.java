package com.nasseryoussef.qa.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Error handling")
class ErrorHandlingTest {

    private static DemoApi api;

    @BeforeAll
    static void setUp() {
        api = DemoApi.create();
    }

    @ParameterizedTest(name = "unknown id on {0} returns 404")
    @ValueSource(strings = {"posts/9999", "comments/9999", "albums/9999", "photos/9999", "todos/9999", "users/9999"})
    void unknownIdsReturn404(String path) {
        assertEquals(404, api.client().get("/" + path).statusCode());
    }

    @Test
    @DisplayName("a 404 body is JSON, not an HTML error page")
    void notFoundBodyIsJson() {
        HttpResponse<String> response = api.posts().rawGet(9999);
        assertEquals(404, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").contains("application/json"),
                "content type was " + response.headers().firstValue("Content-Type").orElse("none"));
        assertTrue(response.body().trim().startsWith("{"), "body was " + response.body());
    }

    @Test
    @DisplayName("a non-numeric id is a 404, not a crash")
    void nonNumericIdIs404() {
        assertEquals(404, api.client().get("/posts/not-a-number").statusCode());
    }

    @Test
    @DisplayName("the demo API accepts a delete but does not persist it")
    void deleteIsNotPersisted() {
        assertEquals(200, api.client().delete("/posts/1").statusCode());
        assertEquals(200, api.posts().rawGet(1).statusCode(),
                "the post is still there: this API echoes writes instead of applying them");
    }
}
