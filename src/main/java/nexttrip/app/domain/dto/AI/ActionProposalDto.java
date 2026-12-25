package nexttrip.app.domain.dto.AI;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import nexttrip.app.common.enums.AI.AiActionType;

@Data
public class ActionProposalDto {
    private AiActionType actionType;

    private JsonNode payload;
}
