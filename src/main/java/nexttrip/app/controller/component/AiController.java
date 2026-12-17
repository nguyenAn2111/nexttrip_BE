package nexttrip.app.controller.component;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import nexttrip.app.client.feign.ai.AiClient;
import nexttrip.app.client.feign.ai.AiClientService;
import nexttrip.app.client.feign.ai.request.AiSuggestionsRequest;
import nexttrip.app.client.feign.ai.response.AiSuggestionsResponse;
import nexttrip.fw.web.rest.vm.BaseResponse;
import org.springframework.web.bind.annotation.*;

@Slf4j
@CrossOrigin(origins = "*")
@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1.0/ai")
@SecurityRequirement(name = "Bearer Authentication")
public class AiController {

    private final AiClientService aiClientService;


    @PostMapping("/suggestions")
    public BaseResponse<?> suggest(@RequestBody AiSuggestionsRequest request) {
        log.info("Suggest Request: {}", request);
        var response =aiClientService.suggest(request);
        log.info("Suggest Response: {}", response);
        return response;
    }
}
