package distributed_sota.user_service.infrastructure;

import distributed_sota.user_service.application.UserRepository;
import distributed_sota.user_service.application.UserNotFoundException;
import distributed_sota.user_service.domain.Email;
import distributed_sota.user_service.domain.User;
import distributed_sota.user_service.domain.UserId;

import java.util.*;

public class InMemoryUserRepository implements UserRepository {

    private final Map<UserId, User> usersById = new HashMap<>();
    private final Map<Email, User> usersByEmail = new HashMap<>();

    @Override
    public void addUser(User user) {
        usersById.put(user.getUserId(), user);
        usersByEmail.put(user.getEmail(), user);
    }

    @Override
    public void updateUser(User user) {
        usersById.put(user.getUserId(), user);
        usersByEmail.put(user.getEmail(), user);
    }

    @Override
    public boolean isPresent(UserId userName) {
        return usersById.containsKey(userName);
    }

    @Override
    public boolean isPresent(Email email) {
        return usersByEmail.containsKey(email);
    }

    @Override
    public User findById(UserId userName) throws UserNotFoundException {
        User user = usersById.get(userName);
        if (user == null) throw new UserNotFoundException(userName);
        return user;
    }

    @Override
    public User findByEmail(Email email) throws UserNotFoundException {
        User user = usersByEmail.get(email);
        if (user == null) throw new UserNotFoundException(email);
        return user;
    }
}
