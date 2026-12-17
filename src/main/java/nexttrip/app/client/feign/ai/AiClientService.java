package nexttrip.app.client.feign.ai;

import lombok.AllArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import nexttrip.app.client.feign.ai.request.AiSuggestionsRequest;
import nexttrip.app.client.feign.ai.response.AiSuggestionsResponse;
import nexttrip.fw.web.rest.vm.BaseResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Service
@Slf4j

public class AiClientService {

    private final AiClient aiClient;
    private final String internalToken;

    public AiClientService(
            AiClient aiClient,
            @Value("${partner.ai.internal-token}") String internalToken
    ) {
        this.aiClient = aiClient;
        this.internalToken = internalToken;
    }

    public BaseResponse<AiSuggestionsResponse> suggest(AiSuggestionsRequest request) {
        AiSuggestionsResponse data = aiClient.suggest(internalToken, request);

        BaseResponse<AiSuggestionsResponse> response = new BaseResponse<>();
        response.setData(data);
        return response;

    }
}
