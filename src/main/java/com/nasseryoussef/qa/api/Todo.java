package com.nasseryoussef.qa.api;

/** A to-do item owned by a user. */
public record Todo(int id, int userId, String title, boolean completed) {
}
