package com.nasseryoussef.qa.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Comments API")
class CommentsApiTest {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[A-Za-z]{2,}$");
    private static DemoApi api;

    @BeforeAll
    static void setUp() {
        api = DemoApi.create();
    }

    @Test
    @DisplayName("the list returns the requested number of comments")
    void listHonoursLimit() {
        assertEquals(5, api.comments().list("_limit=5").size());
    }

    @Test
    @DisplayName("every comment carries a syntactically valid email address")
    void emailsAreValid() {
        List<Comment> comments = api.comments().list("_limit=50");
        assertFalse(comments.isEmpty());
        for (Comment comment : comments) {
            assertTrue(EMAIL.matcher(comment.email()).matches(), "bad email: " + comment.email());
        }
    }

    @Test
    @DisplayName("filtering by post returns that post's comments")
    void filterByPost() {
        List<Comment> comments = api.comments().list("postId=1");
        assertEquals(5, comments.size());
        assertTrue(comments.stream().allMatch(comment -> comment.postId() == 1));
    }

    @Test
    @DisplayName("the nested route and the filter return the same comments")
    void nestedRouteMatchesFilter() {
        List<Comment> nested = api.posts().parseSubList(api.posts().rawGetSub("1/comments"), Comment.class);
        List<Comment> filtered = api.comments().list("postId=1");
        assertEquals(filtered.stream().map(Comment::id).toList(), nested.stream().map(Comment::id).toList());
    }

    @Test
    @DisplayName("an unknown comment returns 404")
    void unknownCommentReturns404() {
        assertEquals(404, api.comments().rawGet(9999).statusCode());
    }
}
