package distributed_sota.user_service.application;

import distributed_sota.user_service.domain.*;

import java.util.logging.Level;
import java.util.logging.Logger;

public class UserServiceImpl implements UserService {

    private static final Logger logger = Logger.getLogger("[SOTA User Service]");
    private final UserRepository userRepository;
    private final DeliveryPort deliveryPort;

    public UserServiceImpl(UserRepository userRepository, DeliveryPort deliveryPort) {
        this.userRepository = userRepository;
        this.deliveryPort = deliveryPort;
    }

    // --- User management ---
    @Override
    public User registerUser(String name, Email email, Password password) throws UserAlreadyRegisterException, EmailAlreadyExistException {
        logger.log(Level.INFO, "Register User: " + name);

        if (userRepository.isPresent(email)) throw new EmailAlreadyExistException();

        UserId userId;
        int attempts = 0;
        do {
            userId = UserId.fromUsername(name);
            attempts++;
            if (attempts > 10) throw new UserAlreadyRegisterException();
        } while (userRepository.isPresent(userId));

        User user = new User(userId, password, email);
        userRepository.addUser(user);
        return user;
    }

    @Override
    public void changePassword(UserId userId, Password oldPassword, Password newPassword) throws UserNotFoundException, InvalidPasswordException {
        var user = userRepository.findById(userId);
        if (!user.getPassword().matches(oldPassword)) throw new InvalidPasswordException();
        user.withPassword(newPassword);
        userRepository.updateUser(user);
    }

    @Override
    public void updateEmail(UserId userId, Password password, Email newEmail) throws UserNotFoundException, EmailAlreadyExistException, InvalidPasswordException {
        var user = userRepository.findById(userId);
        if (!user.getPassword().matches(password)) throw new InvalidPasswordException();
        if (userRepository.isPresent(newEmail)) throw new EmailAlreadyExistException();
        user.withEmail(newEmail);
        userRepository.updateUser(user);
    }

    @Override
    public UserInfo getUserInfo(UserId userId) throws UserNotFoundException {
        return userRepository.findById(userId).getUserInfo();
    }

    @Override
    public boolean isValidPassword(UserId userId, Password password) throws UserNotFoundException {
        return userRepository.findById(userId).getPassword().matches(password);
    }

    // --- Delivery related ---
    @Override
    public String createDelivery(UserId userId, DeliveryRequestDTO request) throws Exception {
        String deliveryId = deliveryPort.createDelivery(request); // Delivery service returns deliveryId
        User user = userRepository.findById(userId);
        user.addDeliveryId(deliveryId); // store deliveryId in User
        userRepository.updateUser(user);
        return deliveryId;
    }

    @Override
    public DeliveryStatusDTO getDeliveryStatus(UserId userId, String deliveryId) throws Exception {
        return deliveryPort.getDeliveryStatus(deliveryId);
    }

    @Override
    public RemainingDurationDTO getRemainingDuration(UserId userId, String deliveryId) throws Exception {
        return deliveryPort.getRemainingDuration(deliveryId);
    }
}
