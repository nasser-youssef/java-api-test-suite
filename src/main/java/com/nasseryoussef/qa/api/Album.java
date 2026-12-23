package com.nasseryoussef.qa.api;

/** A photo album owned by a user. */
public record Album(int id, int userId, String title) {
}
