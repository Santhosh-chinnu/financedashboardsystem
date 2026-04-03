package demo.finance.dashboard.system.dto.response;


import demo.finance.dashboard.system.models.enums.UserRole;
import demo.finance.dashboard.system.models.enums.UserStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private UserRole role;
    private UserStatus status;
    private String message;
}