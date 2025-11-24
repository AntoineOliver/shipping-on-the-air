package distributed_sota.user_service.infrastructure;

import distributed_sota.user_service.application.UserService;
import distributed_sota.user_service.application.DeliveryPort;
import distributed_sota.user_service.application.DeliveryRequestDTO;
import distributed_sota.user_service.application.DeliveryStatusDTO;
import distributed_sota.user_service.application.RemainingDurationDTO;

import distributed_sota.user_service.domain.Email;
import distributed_sota.user_service.domain.Password;
import distributed_sota.user_service.domain.User;
import distributed_sota.user_service.domain.UserId;
import distributed_sota.user_service.domain.UserInfo;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final DeliveryPort deliveryPort;

    public UserController(UserService userService, DeliveryPort deliveryPort) {
        this.userService = userService;
        this.deliveryPort = deliveryPort;
    }

    // -----------------------------
    // USER MANAGEMENT
    // -----------------------------
    @PostMapping("/register")
    public User registerUser(@RequestParam String name,
                             @RequestParam String email,
                             @RequestParam String password) throws Exception {
        return userService.registerUser(name, new Email(email), new Password(password));
    }

    @GetMapping("/{userId}/info")
    public UserInfo getUserInfo(@PathVariable String userId) throws Exception {
        return userService.getUserInfo(new UserId(userId));
    }

    // -----------------------------
    // DELIVERY OPERATIONS (DTO ONLY)
    // -----------------------------
    @PostMapping("/{userId}/delivery/create")
    public String createDelivery(@PathVariable String userId,
                                 @RequestBody DeliveryRequestDTO request) throws Exception {

        // User service ensures the relation between user and delivery
        return userService.createDelivery(new UserId(userId), request);
    }

    @GetMapping("/{userId}/delivery/{deliveryId}/status")
    public DeliveryStatusDTO getDeliveryStatus(@PathVariable String userId,
                                               @PathVariable String deliveryId) throws Exception {

        return userService.getDeliveryStatus(new UserId(userId), deliveryId);
    }

    @GetMapping("/{userId}/delivery/{deliveryId}/eta")
    public RemainingDurationDTO getRemainingDuration(@PathVariable String userId,
                                                     @PathVariable String deliveryId) throws Exception {

        return userService.getRemainingDuration(new UserId(userId), deliveryId);
    }
}
