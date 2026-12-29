package nexttrip.app.domain.dto.AI;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiConversationContextDto {
    private String destination;

    private String departure;

    private Integer durationDays;

    //So nguoi tham gia du kien
    private Integer numberOfMembers;

    private Long budgetVnd;

    private List<String> preferences;

    private LocalDate startDate;

    private LocalDate endDate;
}
