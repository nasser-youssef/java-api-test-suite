package com.nasseryoussef.qa.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pagination")
class PaginationTest {

    private static DemoApi api;

    @BeforeAll
    static void setUp() {
        api = DemoApi.create();
    }

    @Test
    @DisplayName("the total count header reports the whole collection")
    void totalCountHeader() {
        HttpResponse<String> response = api.posts().rawList("_page=1&_limit=10");
        assertEquals(200, response.statusCode());
        assertEquals("100", response.headers().firstValue("X-Total-Count").orElse("missing"));
        assertEquals(10, api.posts().parseList(response).size());
    }

    @Test
    @DisplayName("page two continues where page one stopped")
    void pagesDoNotOverlap() {
        List<Integer> pageOne = api.posts().list("_page=1&_limit=10").stream().map(Post::id).toList();
        List<Integer> pageTwo = api.posts().list("_page=2&_limit=10").stream().map(Post::id).toList();
        assertEquals(10, pageOne.size());
        assertEquals(10, pageTwo.size());
        assertTrue(Collections.disjoint(pageOne, pageTwo), "page two repeated ids from page one");
    }

    @Test
    @DisplayName("a page past the end returns an empty array")
    void pagePastTheEnd() {
        HttpResponse<String> response = api.posts().rawList("_page=11&_limit=10");
        assertEquals(200, response.statusCode());
        assertEquals("[]", response.body().trim());
    }
}
