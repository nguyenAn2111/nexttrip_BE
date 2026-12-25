package nexttrip.app.service.AI.action;

import com.fasterxml.jackson.databind.JsonNode;
import nexttrip.app.common.enums.AI.AiActionType;
import nexttrip.app.domain.entity.AI.AiConversation;

public interface AiActionHandler {

    AiActionType getType();

    DraftCheck validate(JsonNode payload, AiConversation conversation);

    Integer execute(JsonNode payload, AiConversation conversation);
}
