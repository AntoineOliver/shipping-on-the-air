package distributed_sota.user_service.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testUserCreation() {
        UserId userId = UserId.fromUsername("Alice");
        Password password = new Password("StrongPass1");
        Email email = new Email("alice@test.com");

        User user = new User(userId, password, email);

        assertEquals(userId, user.getID());
        assertEquals(password, user.getPassword());
        assertEquals(email, user.getEmail());
        assertTrue(user.getWhenCreated() > 0);

        UserInfo info = user.getUserInfo();
        assertEquals(userId.value(), info.userId());
        assertEquals(email.value(), info.email());
        assertEquals(user.getWhenCreated(), info.whenCreated());
    }

    @Test
    void testWithPasswordReturnsNewUser() {
        UserId userId = UserId.fromUsername("Bob");
        Password password = new Password("StrongPass1");
        Email email = new Email("bob@test.com");

        User user = new User(userId, password, email);

        Password newPassword = new Password("NewStrong1");
        User updatedUser = user.withPassword(newPassword);


        assertEquals(password, user.getPassword());
        assertEquals(newPassword, updatedUser.getPassword());
        assertEquals(user.getEmail(), updatedUser.getEmail());
        assertEquals(user.getID(), updatedUser.getID());
    }

    @Test
    void testWithEmailReturnsNewUser() {
        UserId userId = UserId.fromUsername("Charlie");
        Password password = new Password("StrongPass1");
        Email email = new Email("charlie@old.com");

        User user = new User(userId, password, email);

        Email newEmail = new Email("charlie@new.com");
        User updatedUser = user.withEmail(newEmail);

        assertEquals(email, user.getEmail());
        assertEquals(newEmail, updatedUser.getEmail());
        assertEquals(user.getPassword(), updatedUser.getPassword());
        assertEquals(user.getID(), updatedUser.getID());
    }
}
