package com.nasseryoussef.qa.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Todos API")
class TodosApiTest {

    private static DemoApi api;

    @BeforeAll
    static void setUp() {
        api = DemoApi.create();
    }

    @Test
    @DisplayName("completed and open items partition the list")
    void completedPartition() {
        List<Todo> done = api.todos().list("completed=true");
        List<Todo> open = api.todos().list("completed=false");
        assertEquals(90, done.size());
        assertEquals(110, open.size());
        assertTrue(done.stream().allMatch(Todo::completed));
        assertTrue(open.stream().noneMatch(Todo::completed));
    }

    @Test
    @DisplayName("a user's todos are all theirs")
    void filterByUser() {
        List<Todo> todos = api.todos().list("userId=1");
        assertEquals(20, todos.size());
        assertTrue(todos.stream().allMatch(todo -> todo.userId() == 1));
    }

    @Test
    @DisplayName("every todo has a title")
    void titlesArePresent() {
        for (Todo todo : api.todos().list("_limit=20")) {
            assertNotNull(todo.title());
            assertFalse(todo.title().isBlank());
        }
    }

    @Test
    @DisplayName("an unknown todo returns 404")
    void unknownTodoReturns404() {
        assertEquals(404, api.todos().rawGet(9999).statusCode());
    }
}
