package nexttrip.app.domain.payload.response.AI;

import lombok.Data;
import nexttrip.app.common.enums.AI.AiIntent;
import nexttrip.app.common.enums.AI.AiResponseType;
import nexttrip.app.domain.dto.AI.PendingActionDto;
import nexttrip.app.domain.dto.AI.QuickActionDto;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AiChatResponse {
    private Integer conversationId;

    private Integer messageId;

    private AiIntent intent;

    private AiResponseType responseType;

    private String content;

    private LocalDateTime createdAt;

    private PendingActionDto pendingAction;

    private List<QuickActionDto> quickActions;
}
