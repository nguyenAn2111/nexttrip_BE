package nexttrip.app.domain.payload.response.AI;

import lombok.Data;
import nexttrip.app.common.enums.AI.AiMessageRole;

import java.time.LocalDateTime;

@Data
public class HistoryMessageResponse {

    private Integer messageId;

    private String content;

    private AiMessageRole role;

    private LocalDateTime createdAt;
}
