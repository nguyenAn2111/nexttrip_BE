package nexttrip.app.domain.payload.response.AI;

import lombok.Data;
import nexttrip.app.common.enums.AI.AiMessageRole;

@Data
public class HistoryMessageResponse {

    private Integer messageId;


    private String message;

    private AiMessageRole role;
}
