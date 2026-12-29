package nexttrip.app.common.enums.AI;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public enum AiIntent {
    SUGGEST_DESTINATION,

    DESTINATION_INFORMATION,

    SUGGEST_ITINERARY,

    SUGGEST_HOTEL,

    SUGGEST_RESTAURANT,

    SUGGEST_BUDGET,

    CREATE_TRIP,

    CREATE_ITINERARY,

    CREATE_FINANCE,

    GENERAL_CHAT,

    UNKNOWN
}
