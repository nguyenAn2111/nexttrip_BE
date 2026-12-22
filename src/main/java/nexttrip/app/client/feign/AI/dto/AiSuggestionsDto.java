package nexttrip.app.client.feign.AI.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AiSuggestionsDto {
    String destination;
    String reason;
}
