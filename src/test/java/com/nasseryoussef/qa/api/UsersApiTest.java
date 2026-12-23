package com.nasseryoussef.qa.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Users API")
class UsersApiTest {

    private static DemoApi api;

    @BeforeAll
    static void setUp() {
        api = DemoApi.create();
    }

    @Test
    @DisplayName("the list returns ten users")
    void listReturnsTenUsers() {
        assertEquals(10, api.users().list().size());
    }

    @Test
    @DisplayName("a user carries its nested address with usable coordinates")
    void addressIsNestedAndValid() {
        User user = api.users().get(1);
        assertNotNull(user.address());
        assertFalse(user.address().city().isBlank());
        assertNotNull(user.address().geo());
        assertTrue(user.address().geo().lat() >= -90 && user.address().geo().lat() <= 90,
                "latitude out of range: " + user.address().geo().lat());
        assertTrue(user.address().geo().lng() >= -180 && user.address().geo().lng() <= 180,
                "longitude out of range: " + user.address().geo().lng());
    }

    @Test
    @DisplayName("a user carries its nested company")
    void companyIsNested() {
        User user = api.users().get(1);
        assertNotNull(user.company());
        assertFalse(user.company().name().isBlank());
    }

    @Test
    @DisplayName("usernames are unique across the list")
    void usernamesAreUnique() {
        Set<String> usernames = new HashSet<>();
        for (User user : api.users().list()) {
            assertTrue(usernames.add(user.username()), "duplicate username: " + user.username());
        }
    }

    @Test
    @DisplayName("websites are bare hosts, not full URLs")
    void websitesAreHosts() {
        for (User user : api.users().list()) {
            assertFalse(user.website().startsWith("http"), "website carries a scheme: " + user.website());
            assertTrue(user.website().contains("."), "website is not a host: " + user.website());
        }
    }

    @Test
    @DisplayName("an unknown user returns 404")
    void unknownUserReturns404() {
        assertEquals(404, api.users().rawGet(9999).statusCode());
    }
}
