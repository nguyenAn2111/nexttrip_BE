package nexttrip.app.service.AI;

import nexttrip.app.domain.payload.request.AI.AiChatRequest;
import nexttrip.app.domain.payload.response.AI.AiChatResponse;
import org.springframework.stereotype.Service;

@Service
public interface AiChatService {

    AiChatResponse chat(AiChatRequest request);
}
