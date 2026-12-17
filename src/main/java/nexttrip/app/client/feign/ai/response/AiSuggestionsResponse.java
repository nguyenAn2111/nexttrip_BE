package nexttrip.app.client.feign.ai.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import nexttrip.app.client.feign.ai.dto.AiSuggestionsDto;

import java.util.List;

@Data
@NoArgsConstructor
public class AiSuggestionsResponse {
    List<AiSuggestionsDto> suggestions;
}
