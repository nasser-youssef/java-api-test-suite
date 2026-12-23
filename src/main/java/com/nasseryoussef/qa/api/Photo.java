package com.nasseryoussef.qa.api;

/** A photo inside an album. */
public record Photo(int id, int albumId, String title, String url, String thumbnailUrl) {
}
