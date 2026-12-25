package nexttrip.app.domain.payload.request.AI;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ConfirmActionRequest {

    @NotNull
    @Positive
    private Long revision;
}
