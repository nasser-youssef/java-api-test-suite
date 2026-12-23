package com.nasseryoussef.qa.api;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Typed access to one REST resource. The mapping lives here, so a contract
 * change surfaces as one failing test instead of a broken assertion somewhere
 * else in the suite.
 */
public class ResourceApi<T> {

    private final ApiClient client;
    private final ObjectMapper mapper;
    private final String path;
    private final Class<T> type;

    public ResourceApi(ApiClient client, ObjectMapper mapper, String path, Class<T> type) {
        this.client = client;
        this.mapper = mapper;
        this.path = path.startsWith("/") ? path : "/" + path;
        this.type = type;
    }

    public String path() {
        return path;
    }

    public HttpResponse<String> rawList(String query) {
        String suffix = (query == null || query.isBlank()) ? "" : "?" + query;
        return client.get(path + suffix);
    }

    public List<T> list(String query) {
        return parseList(rawList(query));
    }

    public List<T> list() {
        return list("");
    }

    public HttpResponse<String> rawGet(int id) {
        return client.get(path + "/" + id);
    }

    public T get(int id) {
        return parse(rawGet(id));
    }

    public HttpResponse<String> rawGetSub(String subPath) {
        return client.get(path + "/" + subPath);
    }

    public HttpResponse<String> rawPost(String json) {
        return client.post(path, json);
    }

    public T parse(HttpResponse<String> response) {
        try {
            return mapper.readValue(response.body(), type);
        } catch (IOException error) {
            throw new UncheckedIOException("could not map " + type.getSimpleName() + " from " + response.body(), error);
        }
    }

    public List<T> parseList(HttpResponse<String> response) {
        try {
            return mapper.readValue(response.body(),
                    mapper.getTypeFactory().constructCollectionType(List.class, type));
        } catch (IOException error) {
            throw new UncheckedIOException("could not map a list of " + type.getSimpleName(), error);
        }
    }

    /** Parses a sub-resource collection, for example the comments of one post. */
    public <S> List<S> parseSubList(HttpResponse<String> response, Class<S> subType) {
        try {
            return mapper.readValue(response.body(),
                    mapper.getTypeFactory().constructCollectionType(List.class, subType));
        } catch (IOException error) {
            throw new UncheckedIOException("could not map a list of " + subType.getSimpleName(), error);
        }
    }
}
