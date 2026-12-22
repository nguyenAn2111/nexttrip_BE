package nexttrip.app.domain.dto.AI;

import lombok.Data;
import nexttrip.app.common.enums.AI.AiMessageRole;

@Data
public class AiMessageDto {
    private Integer messageId;
    private Integer conversationId;
    private AiMessageRole role;
    private String content;
}
