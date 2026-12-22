package com.nasseryoussef.qa.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

/** Typed calls against the /posts resource, with JSON parsing kept out of the tests. */
public class PostApi {

    private final ApiClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public PostApi(ApiClient client) {
        this.client = client;
    }

    public HttpResponse<String> rawList(int limit) {
        return client.get("/posts?_limit=" + limit);
    }

    public HttpResponse<String> rawGet(int id) {
        return client.get("/posts/" + id);
    }

    public HttpResponse<String> rawCreate(String title, String body, int userId) {
        String payload = String.format(
                "{\"title\":\"%s\",\"body\":\"%s\",\"userId\":%d}", title, body, userId);
        return client.post("/posts", payload);
    }

    public List<Post> list(int limit) {
        return parseList(rawList(limit).body());
    }

    public Post get(int id) {
        return parse(rawGet(id).body());
    }

    public Post parse(String json) {
        try {
            return mapper.readValue(json, Post.class);
        } catch (Exception failure) {
            throw new IllegalStateException("could not parse post: " + json, failure);
        }
    }

    public List<Post> parseList(String json) {
        try {
            return mapper.readValue(json, new TypeReference<List<Post>>() { });
        } catch (Exception failure) {
            throw new IllegalStateException("could not parse post list", failure);
        }
    }

    public Map<String, Object> parseMap(String json) {
        try {
            return mapper.readValue(json, new TypeReference<Map<String, Object>>() { });
        } catch (Exception failure) {
            throw new IllegalStateException("could not parse object", failure);
        }
    }
}
