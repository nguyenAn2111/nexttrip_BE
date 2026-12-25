package nexttrip.app.common.enums.AI;

import lombok.Getter;

@Getter
public enum AiActionStatus {
    COLLECTING_INFORMATION,
    WAITING_CONFIRMATION,
    COMPLETED,
    CANCELLED
}
