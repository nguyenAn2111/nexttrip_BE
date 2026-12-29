package nexttrip.app.domain.dto.AI;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuickActionContext {

    private Integer conversationId;

    private Integer tripId;

    private String responseType;

    private String destination;

    private String currentIntent;

    private boolean hasPendingAction;

    private boolean hasItinerary;

    private boolean hasFinanceEstimate;

    private boolean canModifyTrip;
}
