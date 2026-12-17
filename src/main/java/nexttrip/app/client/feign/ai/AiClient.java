package nexttrip.app.client.feign.ai;

import lombok.Value;
import nexttrip.app.client.feign.ai.request.AiSuggestionsRequest;
import nexttrip.app.client.feign.ai.response.AiSuggestionsResponse;
import nexttrip.fw.config.FormFeignEncoderConfig;
import nexttrip.fw.web.rest.vm.BaseResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="ai", url = "${partner.ai.domain}", configuration = FormFeignEncoderConfig.class)
public interface AiClient {

    @PostMapping("${partner.ai.path.suggestions}")
    AiSuggestionsResponse suggest (@RequestHeader("x-internal-token") String internalToken, @RequestBody AiSuggestionsRequest request);

}
