package distributed_sota.user_service.application;

import distributed_sota.user_service.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository userRepository;
    private UserServiceImpl userService;

    @BeforeEach
    void setup() {
        userRepository = mock(UserRepository.class);
        userService = new UserServiceImpl(userRepository);
    }

    // ------------------------
    // registerUser()
    // ------------------------

    @Test
    void registerUserShouldCreateNewUser() throws Exception {
        String name = "antoine";
        Email email = new Email("antoine@example.com");
        Password password = new Password("StrongPass1");

        when(userRepository.findByEmail(email)).thenReturn(null);

        User created = userService.registerUser(name, email, password);

        assertNotNull(created);
        assertEquals(email.value(), created.getEmail().value());
        assertTrue(created.getPassword().matches(password));

        verify(userRepository, times(1)).addUser(any(User.class));
    }

    @Test
    void registerUserShouldThrowIfEmailAlreadyExists() throws Exception {
        Email email = new Email("antoine@example.com");

        when(userRepository.isPresent(email)).thenReturn(true);

        assertThrows(
                EmailAlreadyExistException.class,
                () -> userService.registerUser("antoine", email, new Password("StrongPass1"))
        );
    }


    // ------------------------
    // changePassword()
    // ------------------------

    @Test
    void changePasswordShouldUpdatePassword() throws Exception {
        UserId id = new UserId("antoine-123");
        Password oldPassword = new Password("OldPassword1");
        Password newPassword = new Password("NewPassword2");

        User existing = new User(id, oldPassword, new Email("a@test.com"));

        when(userRepository.findById(id)).thenReturn(existing);

        userService.changePassword(id, oldPassword, newPassword);

        verify(userRepository, times(1)).updateUser(any(User.class));
    }

    @Test
    void changePasswordShouldThrowIfOldPasswordIsWrong() throws UserNotFoundException {
        UserId id = new UserId("antoine-123");

        User existing = new User(id, new Password("CorrectPass1"), new Email("a@test.com"));
        when(userRepository.findById(id)).thenReturn(existing);

        assertThrows(
                InvalidPasswordException.class,
                () -> userService.changePassword(id, new Password("WrongPass1"), new Password("NewPassword1"))
        );
    }

    // ------------------------
    // updateEmail()
    // ------------------------

    @Test
    void updateEmailShouldWork() throws Exception {
        UserId id = new UserId("antoine-123");
        Password password = new Password("StrongPass1");

        User existing = new User(id, password, new Email("old@test.com"));
        when(userRepository.findById(id)).thenReturn(existing);
        when(userRepository.findByEmail(new Email("new@test.com"))).thenReturn(null);

        userService.updateEmail(id, password, new Email("new@test.com"));

        verify(userRepository, times(1)).updateUser(any(User.class));
    }

    @Test
    void updateEmailShouldThrowIfEmailAlreadyExists() throws Exception {
        UserId id = new UserId("antoine-123");
        Password password = new Password("StrongPass1");

        when(userRepository.findById(id)).thenReturn(
                new User(id, password, new Email("old@test.com"))
        );

        when(userRepository.isPresent(new Email("new@test.com")))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistException.class,
                () -> userService.updateEmail(id, password, new Email("new@test.com"))
        );
    }

    // ------------------------
    // getUserInfo()
    // ------------------------

    @Test
    void getUserInfoShouldReturnInfo() throws Exception {
        UserId id = new UserId("antoine-123");
        User user = new User(id, new Password("StrongPass1"), new Email("a@test.com"), 12345L);

        when(userRepository.findById(id)).thenReturn(user);

        UserInfo info = userService.getUserInfo(id);

        assertEquals("antoine-123", info.userId());
        assertEquals("a@test.com", info.email());
        assertEquals(12345L, info.whenCreated());
    }

    // ------------------------
    // isValidPassword()
    // ------------------------

    @Test
    void isValidPasswordShouldReturnTrue() throws Exception {
        UserId id = new UserId("antoine-123");
        Password password = new Password("StrongPass1");

        when(userRepository.findById(id)).thenReturn(
                new User(id, password, new Email("a@test.com"))
        );

        assertTrue(userService.isValidPassword(id, password));
    }

    @Test
    void isValidPasswordShouldReturnFalse() throws Exception {
        UserId id = new UserId("antoine-123");
        Password correct = new Password("StrongPass1");
        Password wrong = new Password("WrongPass1");

        when(userRepository.findById(id)).thenReturn(
                new User(id, correct, new Email("a@test.com"))
        );

        assertFalse(userService.isValidPassword(id, wrong));
    }
}
