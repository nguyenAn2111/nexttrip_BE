package nexttrip.app.domain.payload.request;

import lombok.Data;

@Data
public class UpdateUserPasswordRequest {
    private String oldPassword;
    private String newPassword;
}
