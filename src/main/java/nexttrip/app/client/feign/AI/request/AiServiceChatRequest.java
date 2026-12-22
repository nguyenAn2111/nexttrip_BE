package nexttrip.app.client.feign.AI.request;

import lombok.Data;
import nexttrip.app.client.feign.AI.dto.AiHistoryMessageDto;
import nexttrip.app.common.enums.AI.AiIntent;

import java.util.List;

@Data
public class AiServiceChatRequest {

    private Integer conversationId;

    private String message;

    private AiIntent intentHint;

    private List<AiHistoryMessageDto> history;

}
