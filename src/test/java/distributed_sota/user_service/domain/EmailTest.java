package distributed_sota.user_service.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {

    @Test
    void validEmailShouldBeAccepted() {
        Email mail = new Email("antoine@example.com");
        assertEquals("antoine@example.com", mail.value());
    }

    @Test
    void emailCannotBeNull() {
        assertThrows(NullPointerException.class, () -> new Email(null));
    }

    @Test
    void emailCannotBeBlank() {
        assertThrows(IllegalArgumentException.class, () -> new Email("  "));
    }

    @Test
    void invalidEmailShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> new Email("invalid-email"));
        assertThrows(IllegalArgumentException.class, () -> new Email("wrong@format@bad"));
        assertThrows(IllegalArgumentException.class, () -> new Email("@missingName.com"));
        assertThrows(IllegalArgumentException.class, () -> new Email("missingAtSymbol.com"));
    }

    @Test
    void validSimpleEmailShouldWork() {
        Email mail = new Email("simple@test.fr");
        assertEquals("simple@test.fr", mail.value());
    }
}
