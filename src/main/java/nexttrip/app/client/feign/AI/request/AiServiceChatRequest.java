package nexttrip.app.client.feign.AI.request;


import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import nexttrip.app.client.feign.AI.dto.AiHistoryMessageDto;
import nexttrip.app.common.enums.AI.AiIntent;
import nexttrip.app.domain.dto.AI.AiConversationContextDto;
import nexttrip.app.domain.dto.AI.PendingActionDto;

import java.util.List;

@Data
public class AiServiceChatRequest {

    private Integer conversationId;

    private String message;

    private AiIntent intentHint;

    private List<AiHistoryMessageDto> history;

    private PendingActionDto pendingAction;

    private AiConversationContextDto context;

}
