package nexttrip.app.client.feign.AI;

import nexttrip.app.client.feign.AI.request.AiServiceChatRequest;
import nexttrip.app.client.feign.AI.request.AiSuggestionsRequest;
import nexttrip.app.client.feign.AI.response.AiServiceChatResponse;
import nexttrip.app.client.feign.AI.response.AiSuggestionsResponse;
import nexttrip.fw.config.FormFeignEncoderConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="ai", url = "${partner.ai.domain}", configuration = FormFeignEncoderConfig.class)
public interface AiClient {

    @PostMapping("${partner.ai.path.suggestions}")
    AiSuggestionsResponse suggest (@RequestHeader("x-internal-token") String internalToken, @RequestBody AiSuggestionsRequest request);

    @PostMapping("${partner.ai.path.chat}")
    AiServiceChatResponse chat(@RequestHeader("x-internal-token") String internalToken, @RequestBody AiServiceChatRequest request);


}
