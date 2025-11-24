package distributed_sota.notification_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.user_service.domain.UserId;

@OutBoundPort
public interface UserInfoPort {
    String getEmail(UserId userId);
}
