package distributed_sota.payment_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.payment_service.domain.UserId;

@OutBoundPort
public interface UserServicePort {
    boolean userExists(UserId userId);
}
