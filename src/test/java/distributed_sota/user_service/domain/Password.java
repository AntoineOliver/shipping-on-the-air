package distributed_sota.user_service.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordTest {

    @Test
    void validPasswordShouldBeAccepted() {
        Password p = new Password("StrongPass1");
        assertNotNull(p.value());
    }

    @Test
    void weakPasswordTooShortShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> new Password("Ab1"));
    }

    @Test
    void weakPasswordWithoutUppercaseShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> new Password("weakpass1"));
    }

    @Test
    void weakPasswordWithoutDigitShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> new Password("Weakpass"));
    }

    @Test
    void samePasswordShouldProduceSameHash() {
        Password p1 = new Password("StrongPass1");
        Password p2 = new Password("StrongPass1");

        assertEquals(p1.value(), p2.value());
        assertTrue(p1.matches(p2));
    }

    @Test
    void differentPasswordsShouldProduceDifferentHash() {
        Password p1 = new Password("StrongPass1");
        Password p2 = new Password("AnotherPass2");

        assertNotEquals(p1.value(), p2.value());
        assertFalse(p1.matches(p2));
    }
}
