package com.nasseryoussef.qa.api;

/** A comment on a post. */
public record Comment(int id, int postId, String name, String email, String body) {
}
