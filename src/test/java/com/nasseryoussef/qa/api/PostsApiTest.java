package com.nasseryoussef.qa.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Contract and behaviour tests for the posts resource of the demo API.
 * Run with: mvn test
 */
@DisplayName("Posts API")
class PostsApiTest {

    private static DemoApi api;

    @BeforeAll
    static void setUp() {
        api = DemoApi.create();
    }

    @Test
    @DisplayName("listing posts returns 200 and a JSON body")
    void listReturnsOk() {
        HttpResponse<String> response = api.posts().rawList("_limit=10");
        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").contains("application/json"),
                "content type was " + response.headers().firstValue("Content-Type").orElse("none"));
    }

    @Test
    @DisplayName("the content type declares UTF-8")
    void contentTypeIsUtf8() {
        String contentType = api.posts().rawList("_limit=1").headers().firstValue("Content-Type").orElse("");
        assertTrue(contentType.toLowerCase().contains("charset=utf-8"), "content type was " + contentType);
    }

    @Test
    @DisplayName("the list honours the requested limit")
    void listHonoursLimit() {
        assertEquals(10, api.posts().list("_limit=10").size());
        assertEquals(3, api.posts().list("_limit=3").size());
    }

    @Test
    @DisplayName("every post in the list carries the fields the client relies on")
    void everyPostIsComplete() {
        List<Post> posts = api.posts().list("_limit=10");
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
        HttpResponse<String> response = api.posts().rawGet(1);
        assertEquals(200, response.statusCode());
        assertEquals(1, api.posts().get(1).id());
    }

    @Test
    @DisplayName("an id that does not exist returns 404")
    void unknownPostReturns404() {
        assertEquals(404, api.posts().rawGet(9999).statusCode());
    }

    @Test
    @DisplayName("creating a post echoes the payload back with a new id")
    void createReturnsThePayload() {
        String body = """
                {"title":"regression check","body":"written by the suite","userId":3}""";
        HttpResponse<String> response = api.posts().rawPost(body);
        assertEquals(201, response.statusCode());
        Post created = api.posts().parse(response);
        assertEquals("regression check", created.title());
        assertEquals("written by the suite", created.body());
        assertEquals(3, created.userId());
        assertTrue(created.id() > 100, "the demo API assigns an id above the seeded range");
    }

    @Test
    @DisplayName("filtering by user returns only that user's posts")
    void filterByUser() {
        List<Post> posts = api.posts().list("userId=1");
        assertEquals(10, posts.size());
        assertTrue(posts.stream().allMatch(post -> post.userId() == 1));
    }

    @Test
    @DisplayName("the comments of a post are reachable as a sub-resource")
    void nestedComments() {
        HttpResponse<String> response = api.posts().rawGetSub("1/comments");
        assertEquals(200, response.statusCode());
        List<Comment> comments = api.posts().parseSubList(response, Comment.class);
        assertEquals(5, comments.size());
        assertTrue(comments.stream().allMatch(comment -> comment.postId() == 1));
    }

    @Test
    @DisplayName("an empty result set is an empty array, not an error")
    void emptyResultIsAnArray() {
        HttpResponse<String> response = api.posts().rawList("userId=99999");
        assertEquals(200, response.statusCode());
        assertEquals("[]", response.body().trim());
    }
}
