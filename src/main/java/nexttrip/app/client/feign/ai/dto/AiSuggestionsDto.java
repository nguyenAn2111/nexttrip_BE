package nexttrip.app.client.feign.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AiSuggestionsDto {
    String destination;
    String reason;
}
