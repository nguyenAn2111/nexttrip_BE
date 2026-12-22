package nexttrip.app.service.AI;

import nexttrip.app.client.feign.AI.dto.AiHistoryMessageDto;
import nexttrip.app.common.enums.AI.AiMessageRole;
import nexttrip.app.domain.dto.AI.AiConversationDto;
import nexttrip.app.domain.dto.AI.AiMessageDto;
import nexttrip.app.domain.entity.AI.AiConversation;
import nexttrip.app.domain.payload.response.AI.HistoryMessageResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AiConversationService {

    AiConversationDto createConversation(String message);

    List<AiConversationDto> getOwnedConversations();

    AiConversationDto getCurrentConversation(Integer conversationId);

    List<AiHistoryMessageDto> getRecentHistory(Integer conversationId);

    List<HistoryMessageResponse> getHistoryMessages(Integer conversationId);

    AiMessageDto saveMessage(Integer conversationId, AiMessageRole role, String content);

    void updateConversationTime(Integer conversationId);
}
