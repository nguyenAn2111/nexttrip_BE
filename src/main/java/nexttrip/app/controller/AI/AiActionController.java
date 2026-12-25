package nexttrip.app.controller.AI;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nexttrip.app.domain.dto.AI.PendingActionDto;
import nexttrip.app.domain.payload.request.AI.ConfirmActionRequest;
import nexttrip.app.service.AI.AiActionService;
import nexttrip.fw.web.rest.vm.BaseResponse;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@Slf4j
@CrossOrigin(origins = "*")
@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1.0/ai/actions")
@SecurityRequirement(name = "Bearer Authentication")
public class AiActionController {

    private final AiActionService aiActionService;

    @PostMapping("/{actionId}/confirm")
    public BaseResponse<?> confirmAction(@PathVariable UUID actionId, @Valid @RequestBody ConfirmActionRequest request) {
        log.info("Received request for confirm action {}", actionId);
        var response = aiActionService.confirm(actionId, request.getRevision());
        log.info("Confirmed action {}", actionId);
        return BaseResponse.ok(response);

    }


    @PostMapping("/{actionId}/cancel")
    public BaseResponse<?> cancelAction(@PathVariable UUID actionId, @Valid @RequestBody ConfirmActionRequest request) {
        log.info("Received request for cancel action {}", actionId);
        var response = aiActionService.cancel(actionId, request.getRevision());
        log.info("Cancelled action {}", actionId);
        return BaseResponse.ok(response);

    }

    @GetMapping("/conversations/{conversationId}/pending-action")
    public BaseResponse<?> getPendingActions(@PathVariable Integer conversationId) {
        log.info("Received request for get pending actions for conversation {}", conversationId);
        var response = aiActionService.getPendingAction(conversationId);
        log.info("Get pending actions for conversation {}", conversationId);
        return  BaseResponse.ok(response);
    }


}
