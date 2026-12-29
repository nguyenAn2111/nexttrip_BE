package nexttrip.app.service.AI;

import lombok.RequiredArgsConstructor;
import nexttrip.app.domain.dto.AI.AiConversationStateDto;
import nexttrip.app.domain.dto.AI.PendingActionDto;
import nexttrip.app.domain.dto.AI.QuickActionContext;
import nexttrip.app.domain.entity.AI.AiConversation;
import nexttrip.app.repository.AI.AiConversationsRepository;
import nexttrip.app.service.AI.action.QuickActionService;
import nexttrip.fw.utils.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AiConversationStateService {

    private final AiConversationsRepository
            conversationRepository;

    private final AiActionService aiActionService;

    private final QuickActionService quickActionService;

    @Transactional(readOnly = true)
    public AiConversationStateDto getState(
            Integer conversationId) {

        Integer userId =
                SecurityUtils.getCurrentUserIdLogin();

        if (userId == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED
            );
        }

        AiConversation conversation =
                conversationRepository
                        .findByConversationIdAndUserId(
                                conversationId,
                                userId
                        )
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Conversation not found"
                                )
                        );

        PendingActionDto pendingAction =
                aiActionService.getPendingAction(conversationId);

        QuickActionContext context =
                quickActionService.buildQuickActionContext(
                        conversation,
                        pendingAction,
                        userId
                );

        return AiConversationStateDto.builder()

                .conversationId(conversationId)

                .tripId(conversation.getTripId())

                .pendingAction(pendingAction)

                .quickActions(
                        quickActionService.resolve(context)
                )

                .build();
    }
}
