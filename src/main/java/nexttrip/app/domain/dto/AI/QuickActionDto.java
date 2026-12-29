package nexttrip.app.domain.dto.AI;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QuickActionDto {

    private String label;

    private String intent;

    private String icon;
}
