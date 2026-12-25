package nexttrip.app.domain.payload.response.AI;

import lombok.Data;
import nexttrip.app.common.enums.AI.AiIntent;
import nexttrip.app.common.enums.AI.AiResponseType;
import nexttrip.app.domain.dto.AI.PendingActionDto;

import java.time.LocalDateTime;

@Data
public class AiChatResponse {
    private Integer conversationId;

    private Integer messageId;

    private AiIntent intent;

    private AiResponseType responseType;

    private String content;

    private LocalDateTime createdAt;

    private PendingActionDto pendingAction;
}
