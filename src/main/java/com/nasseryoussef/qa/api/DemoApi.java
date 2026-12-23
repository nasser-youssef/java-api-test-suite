package com.nasseryoussef.qa.api;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

/** One entry point for every resource of the demo API. */
public class DemoApi {

    private final ApiClient client;
    private final ObjectMapper mapper;

    private DemoApi(ApiClient client) {
        this.client = client;
        this.mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static DemoApi create() {
        return new DemoApi(ApiClient.againstDemoApi());
    }

    public static DemoApi against(String baseUrl) {
        return new DemoApi(new ApiClient(baseUrl));
    }

    public ApiClient client() {
        return client;
    }

    public ObjectMapper mapper() {
        return mapper;
    }

    public ResourceApi<Post> posts() {
        return new ResourceApi<>(client, mapper, "posts", Post.class);
    }

    public ResourceApi<Comment> comments() {
        return new ResourceApi<>(client, mapper, "comments", Comment.class);
    }

    public ResourceApi<Album> albums() {
        return new ResourceApi<>(client, mapper, "albums", Album.class);
    }

    public ResourceApi<Photo> photos() {
        return new ResourceApi<>(client, mapper, "photos", Photo.class);
    }

    public ResourceApi<Todo> todos() {
        return new ResourceApi<>(client, mapper, "todos", Todo.class);
    }

    public ResourceApi<User> users() {
        return new ResourceApi<>(client, mapper, "users", User.class);
    }
}
