package nexttrip.app.domain.payload.request.AI;

import lombok.Data;

@Data
public class AiCreateTripDraftRequest {

    private String destination;

    private String title;
    private String description;
    private String startDate;
    private String endDate;

    private Integer durationDays;
}
