package nexttrip.app.controller.AI;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nexttrip.app.client.feign.AI.AiClientService;
import nexttrip.app.client.feign.AI.request.AiSuggestionsRequest;
import nexttrip.app.domain.payload.request.AI.AiChatRequest;
import nexttrip.app.service.AI.AiChatService;
import nexttrip.app.service.AI.AiConversationService;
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
    private final AiChatService aiChatService;
    private final AiConversationService aiConversationService;


    @PostMapping("/suggestions")
    public BaseResponse<?> suggest(@RequestBody AiSuggestionsRequest request) {
        log.info("Suggest Request: {}", request);
        var response =aiClientService.suggest(request);
        log.info("Suggest Response: {}", response);
        return BaseResponse.ok(response);
    }

    @PostMapping("/chat")
    public BaseResponse<?> chat (@RequestBody AiChatRequest request){
        log.info("Chat Request: {}", request);
        var response = aiChatService.chat(request);
        log.info("Chat Response: {}", response);
        return BaseResponse.ok(response);
    }

    @GetMapping("/conversations")
    public BaseResponse<?> conversation() {
        log.info("Conversation Request");
        var response = aiConversationService.getOwnedConversations();
        log.info("Conversation Response: {}", response);
        return BaseResponse.ok(response);

    }

    @GetMapping("/conversations/{conversationId}/messages")
    public BaseResponse<?> getHistoryMessage(@PathVariable Integer conversationId) {
        log.info("Get History Messages Request");
        var response = aiConversationService.getHistoryMessages(conversationId);
        log.info("Get History Messages Response: {}", response);
        return BaseResponse.ok(response);

    }

}
