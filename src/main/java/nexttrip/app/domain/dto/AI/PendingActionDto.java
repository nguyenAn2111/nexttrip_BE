package nexttrip.app.domain.dto.AI;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import nexttrip.app.common.enums.AI.AiActionStatus;
import nexttrip.app.common.enums.AI.AiActionType;

import java.util.UUID;

@Data
public class PendingActionDto {
    private UUID actionId;

    private AiActionType actionType;

    private AiActionStatus status;

    private JsonNode payload;

    private Long revision;

    private Integer resultTripId;
}
