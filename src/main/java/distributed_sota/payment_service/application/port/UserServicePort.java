package distributed_sota.payment_service.application.port;

import common.hexagonal.OutBoundPort;

@OutBoundPort
public interface UserServicePort {
    boolean userExists(String userId);
}
