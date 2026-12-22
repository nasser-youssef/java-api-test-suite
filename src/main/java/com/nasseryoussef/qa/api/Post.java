package com.nasseryoussef.qa.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** A post as the demo API returns it. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Post(int userId, int id, String title, String body) {
}
