package com.nasseryoussef.qa.api;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The shape of the payload, checked field by field. A field that appears or
 * disappears without the client being updated breaks one of these tests rather
 * than a downstream consumer.
 */
@DisplayName("Response contract")
class ContractTest {

    private static DemoApi api;

    @BeforeAll
    static void setUp() {
        api = DemoApi.create();
    }

    private static Set<String> fieldsOf(String body) throws IOException {
        JsonNode first = api.mapper().readTree(body).get(0);
        Set<String> names = new TreeSet<>();
        first.fieldNames().forEachRemaining(names::add);
        return names;
    }

    @Test
    @DisplayName("a post carries exactly its four documented fields")
    void postFields() throws IOException {
        assertEquals(Set.of("body", "id", "title", "userId"), fieldsOf(api.posts().rawList("_limit=1").body()));
    }

    @Test
    @DisplayName("a comment carries exactly its five documented fields")
    void commentFields() throws IOException {
        assertEquals(Set.of("body", "email", "id", "name", "postId"), fieldsOf(api.comments().rawList("_limit=1").body()));
    }

    @Test
    @DisplayName("an album carries exactly its three documented fields")
    void albumFields() throws IOException {
        assertEquals(Set.of("id", "title", "userId"), fieldsOf(api.albums().rawList("_limit=1").body()));
    }

    @Test
    @DisplayName("a photo carries exactly its five documented fields")
    void photoFields() throws IOException {
        assertEquals(Set.of("albumId", "id", "thumbnailUrl", "title", "url"),
                fieldsOf(api.photos().rawList("_limit=1").body()));
    }

    @Test
    @DisplayName("a todo carries exactly its four documented fields")
    void todoFields() throws IOException {
        assertEquals(Set.of("completed", "id", "title", "userId"), fieldsOf(api.todos().rawList("_limit=1").body()));
    }

    @Test
    @DisplayName("a user carries its eight documented fields, nested objects included")
    void userFields() throws IOException {
        assertEquals(Set.of("address", "company", "email", "id", "name", "phone", "username", "website"),
                fieldsOf(api.users().rawList("_limit=1").body()));
    }
}
