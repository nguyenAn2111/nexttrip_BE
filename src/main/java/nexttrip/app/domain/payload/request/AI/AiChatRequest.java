package nexttrip.app.domain.payload.request.AI;

import lombok.Data;
import nexttrip.app.common.enums.AI.AiIntent;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class AiChatRequest {
    private Integer conversationId;

    @NotBlank(message = "Message must not be empty")
    @Size(max = 4000)
    private String message;

    private AiIntent intentHint;
}
