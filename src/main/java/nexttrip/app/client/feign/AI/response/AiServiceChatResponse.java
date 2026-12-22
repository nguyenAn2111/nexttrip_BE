package nexttrip.app.client.feign.AI.response;

import lombok.Data;
import nexttrip.app.common.enums.AI.AiIntent;
import nexttrip.app.common.enums.AI.AiResponseType;

@Data
public class AiServiceChatResponse {
    private AiIntent intent;

    private AiResponseType responseType;

    private String content;
}
