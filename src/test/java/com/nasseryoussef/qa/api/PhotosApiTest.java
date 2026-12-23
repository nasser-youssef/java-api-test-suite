package com.nasseryoussef.qa.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Photos API")
class PhotosApiTest {

    private static DemoApi api;

    @BeforeAll
    static void setUp() {
        api = DemoApi.create();
    }

    @Test
    @DisplayName("the list returns the requested number of photos")
    void listHonoursLimit() {
        assertEquals(5, api.photos().list("_limit=5").size());
    }

    @Test
    @DisplayName("every photo has two usable image URLs")
    void urlsAreUsable() {
        for (Photo photo : api.photos().list("_limit=10")) {
            assertTrue(photo.url().startsWith("http"), "bad url: " + photo.url());
            assertTrue(photo.thumbnailUrl().startsWith("http"), "bad thumbnail: " + photo.thumbnailUrl());
            assertNotEquals(photo.url(), photo.thumbnailUrl(),
                    "photo " + photo.id() + " reuses the full image as its thumbnail");
        }
    }

    @Test
    @DisplayName("filtering by album returns only that album's photos")
    void filterByAlbum() {
        List<Photo> photos = api.photos().list("albumId=2");
        assertEquals(50, photos.size());
        assertTrue(photos.stream().allMatch(photo -> photo.albumId() == 2));
    }

    @Test
    @DisplayName("an unknown photo returns 404")
    void unknownPhotoReturns404() {
        assertEquals(404, api.photos().rawGet(9999).statusCode());
    }
}
