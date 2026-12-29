package nexttrip.app.service.AI.action;

import nexttrip.app.client.feign.AI.response.AiServiceChatResponse;
import nexttrip.app.domain.dto.AI.PendingActionDto;
import nexttrip.app.domain.dto.AI.QuickActionContext;
import nexttrip.app.domain.dto.AI.QuickActionDto;
import nexttrip.app.domain.entity.AI.AiConversation;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface QuickActionService {

    List<QuickActionDto> resolve(QuickActionContext context);

    QuickActionContext buildQuickActionContext(
            AiConversation conversation,
//            AiServiceChatResponse aiResponse,
            PendingActionDto pendingAction,
            Integer userId
    );
}
