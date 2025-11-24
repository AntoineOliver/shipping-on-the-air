package distributed_sota.user_service.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserIdTest {

    @Test
    void validUserIdShouldBeCreated() {
        UserId id = new UserId("antoine_42-123");
        assertEquals("antoine_42-123", id.value());
    }

    @Test
    void userIdCannotBeNull() {
        assertThrows(NullPointerException.class, () -> new UserId(null));
    }

    @Test
    void userIdCannotBeBlank() {
        assertThrows(IllegalArgumentException.class, () -> new UserId("   "));
    }

    @Test
    void invalidFormatShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new UserId("antoine"));
        assertThrows(IllegalArgumentException.class, () -> new UserId("antoine-12"));
        assertThrows(IllegalArgumentException.class, () -> new UserId("antoine-1234"));
        assertThrows(IllegalArgumentException.class, () -> new UserId("antoine-abc"));
    }

    @Test
    void fromUsernameShouldGenerateValidUserId() {
        UserId id = UserId.fromUsername("antoine");

        assertNotNull(id);
        assertTrue(id.value().matches("^antoine-[0-9]{3}$"));
    }

    @Test
    void fromUsernameShouldRejectInvalidUsernames() {
        assertThrows(IllegalArgumentException.class, () -> UserId.fromUsername("inv@lid"));
        assertThrows(IllegalArgumentException.class, () -> UserId.fromUsername("name with space"));
        assertThrows(IllegalArgumentException.class, () -> UserId.fromUsername(""));
    }

    @Test
    void twoGeneratedIdsShouldBeDifferent() {
        UserId id1 = UserId.fromUsername("leo");
        UserId id2 = UserId.fromUsername("leo");

        assertNotEquals(id1.value(), id2.value());
    }
}
