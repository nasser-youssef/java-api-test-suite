package com.nasseryoussef.qa.api;

/** Nested address of a user, with its geo coordinates. */
public record Address(String street, String suite, String city, String zipcode, Geo geo) {

    public record Geo(double lat, double lng) {
    }
}
