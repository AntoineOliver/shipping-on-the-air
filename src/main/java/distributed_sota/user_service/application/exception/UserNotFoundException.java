package distributed_sota.user_service.application;

import distributed_sota.user_service.domain.Email;
import distributed_sota.user_service.domain.UserId;

public class UserNotFoundException extends Exception {

    public UserNotFoundException(UserId userName) {
    }

    public UserNotFoundException(Email email) {
    }
}