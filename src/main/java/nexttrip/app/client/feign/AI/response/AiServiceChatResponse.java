package nexttrip.app.client.feign.AI.response;


import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import nexttrip.app.common.enums.AI.AiIntent;
import nexttrip.app.common.enums.AI.AiResponseType;
import nexttrip.app.domain.dto.AI.ActionProposalDto;

@Data
public class AiServiceChatResponse {
    private AiIntent intent;

    private AiResponseType responseType;

    private String content;

    private ActionProposalDto actionProposal;

    private JsonNode contextPatch;
}
