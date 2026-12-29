package nexttrip.app.domain.dto.AI;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiConversationStateDto {
    private Integer conversationId;

    private Integer tripId;

    private PendingActionDto pendingAction;

    private List<QuickActionDto> quickActions;
}
