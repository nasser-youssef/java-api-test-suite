package com.nasseryoussef.qa.api;

/** A user, with the two nested objects the API returns. */
public record User(int id, String name, String username, String email, Address address,
                   String phone, String website, Company company) {
}
