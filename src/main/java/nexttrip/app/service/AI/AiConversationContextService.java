package nexttrip.app.service.AI;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nexttrip.app.domain.dto.AI.AiConversationContextDto;
import nexttrip.app.domain.entity.AI.AiConversation;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiConversationContextService {

    private final ObjectMapper objectMapper;

    private static final Set<String> ALLOWED_FIELDS = Set.of(
            "destination",
            "departure",
            "durationDays",
            "numberOfMembers",
            "budgetVnd",
            "preferences",
            "startDate",
            "endDate"
    );

    public AiConversationContextDto getContext(
            AiConversation conversation) {

        if (!StringUtils.hasText(
                conversation.getContextJson())) {

            return new AiConversationContextDto();
        }

        try {

            return objectMapper.readValue(
                    conversation.getContextJson(),
                    AiConversationContextDto.class
            );

        } catch (JsonProcessingException e) {

            throw new IllegalStateException(
                    "Cannot read conversation context", e
            );
        }
    }

    public AiConversationContextDto applyPatch(
            AiConversation conversation,
            JsonNode patch) {

        AiConversationContextDto currentContext =
                getContext(conversation);

        if (patch == null || !patch.isObject()
                || patch.isEmpty()) {

            return currentContext;
        }

        ObjectNode currentNode =
                objectMapper.valueToTree(currentContext);

        patch.fields().forEachRemaining(entry -> {

            if (ALLOWED_FIELDS.contains(entry.getKey())) {

                currentNode.set(
                        entry.getKey(),
                        entry.getValue()
                );
            }
        });

        try {

            AiConversationContextDto updatedContext =
                    objectMapper.treeToValue(
                            currentNode,
                            AiConversationContextDto.class
                    );

            if (!isValid(updatedContext)) {

                log.warn("Invalid context patch, conversationId={}",
                        conversation.getConversationId());

                return currentContext;
            }

            conversation.setContextJson(
                    objectMapper.writeValueAsString(updatedContext)
            );

            return updatedContext;

        } catch (JsonProcessingException e) {

            log.warn("Failed to apply conversation context patch", e);

            return currentContext;
        }
    }

    private boolean isValid(
            AiConversationContextDto context) {

        if (context.getDurationDays() != null
                && context.getDurationDays() <= 0) {
            return false;
        }

        if (context.getNumberOfMembers() != null
                && context.getNumberOfMembers() <= 0) {
            return false;
        }

        if (context.getBudgetVnd() != null
                && context.getBudgetVnd() < 0) {
            return false;
        }

        if (context.getStartDate() != null
                && context.getEndDate() != null
                && context.getEndDate().isBefore(
                context.getStartDate())) {
            return false;
        }

        return true;
    }
}
