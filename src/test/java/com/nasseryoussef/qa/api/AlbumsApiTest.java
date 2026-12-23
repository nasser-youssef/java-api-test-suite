package com.nasseryoussef.qa.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Albums API")
class AlbumsApiTest {

    private static DemoApi api;

    @BeforeAll
    static void setUp() {
        api = DemoApi.create();
    }

    @Test
    @DisplayName("the list returns complete albums")
    void listIsComplete() {
        List<Album> albums = api.albums().list("_limit=10");
        assertEquals(10, albums.size());
        for (Album album : albums) {
            assertTrue(album.userId() > 0);
            assertNotNull(album.title());
            assertFalse(album.title().isBlank());
        }
    }

    @Test
    @DisplayName("an album's photos are reachable and all belong to it")
    void albumPhotos() {
        List<Photo> photos = api.albums().parseSubList(api.albums().rawGetSub("1/photos"), Photo.class);
        assertEquals(50, photos.size());
        assertTrue(photos.stream().allMatch(photo -> photo.albumId() == 1));
    }

    @Test
    @DisplayName("filtering albums by user returns only that user's albums")
    void filterByUser() {
        List<Album> albums = api.albums().list("userId=2");
        assertFalse(albums.isEmpty());
        assertTrue(albums.stream().allMatch(album -> album.userId() == 2));
    }

    @Test
    @DisplayName("an unknown album returns 404")
    void unknownAlbumReturns404() {
        assertEquals(404, api.albums().rawGet(9999).statusCode());
    }
}
