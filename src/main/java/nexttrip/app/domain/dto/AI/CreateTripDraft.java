package nexttrip.app.domain.dto.AI;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateTripDraft {
    private String destination;

    private String title;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;

    private Integer durationDays;
}
