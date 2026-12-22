package nexttrip.app.client.feign.AI.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import nexttrip.app.client.feign.AI.dto.AiSuggestionsDto;

import java.util.List;

@Data
@NoArgsConstructor
public class AiSuggestionsResponse {
    List<AiSuggestionsDto> suggestions;
}
