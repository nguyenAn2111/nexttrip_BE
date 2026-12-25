package nexttrip.app.service.AI;

import nexttrip.app.client.feign.AI.response.AiServiceChatResponse;
import nexttrip.app.domain.dto.AI.PendingActionDto;
import nexttrip.app.domain.entity.AI.AiConversation;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public interface AiActionService {

    PendingActionDto getPendingAction(Integer conversationId);

    PendingActionDto applyProposal(AiConversation conversation, AiServiceChatResponse aiResponse);


    PendingActionDto confirm(UUID actionId, Long revision);

    PendingActionDto cancel(UUID actionId, Long revision);
}
