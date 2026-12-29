package nexttrip.app.service.AI.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nexttrip.app.client.feign.AI.response.AiServiceChatResponse;
import nexttrip.app.common.enums.AI.AiActionStatus;
import nexttrip.app.common.enums.AI.AiMessageRole;
import nexttrip.app.common.enums.AI.AiResponseType;
import nexttrip.app.domain.dto.AI.ActionProposalDto;
import nexttrip.app.domain.dto.AI.PendingActionDto;
import nexttrip.app.domain.entity.AI.AiAction;
import nexttrip.app.domain.entity.AI.AiConversation;
import nexttrip.app.repository.AI.AiActionRepository;
import nexttrip.app.repository.AI.AiConversationsRepository;
import nexttrip.app.service.AI.AiActionService;
import nexttrip.app.service.AI.AiConversationService;
import nexttrip.app.service.AI.action.handler.AiActionHandler;
import nexttrip.app.service.AI.action.handler.AiActionHandlerRegistry;
import nexttrip.app.service.AI.action.DraftCheck;
import nexttrip.fw.utils.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AiActionServiceImpl implements AiActionService {

    private final AiActionRepository aiActionRepository;

    private final AiActionHandlerRegistry handlerRegistry;

    private final ObjectMapper objectMapper;

    private final AiConversationsRepository conversationRepository;

    private final AiConversationService aiConversationService;

    private static final List<AiActionStatus> ACTIVE_STATUSES =
            List.of(
                    AiActionStatus.COLLECTING_INFORMATION,
                    AiActionStatus.WAITING_CONFIRMATION
            );


    private JsonNode readPayload(String payload) {
        try {
            return objectMapper.readTree(payload);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException(
                    "Invalid persisted action payload", ex
            );
        }
    }

    private PendingActionDto toDto(AiAction action) {

        PendingActionDto dto = new PendingActionDto();

        dto.setActionId(action.getActionId());
        dto.setActionType(action.getActionType());
        dto.setStatus(action.getStatus());
        dto.setRevision(action.getRevision());
        dto.setResultTripId(action.getResultTripId());
        dto.setPayload(readPayload(action.getPayload()));

        return dto;
    }

    @Override
    public PendingActionDto getPendingAction(
            Integer conversationId
    ) {
        return aiActionRepository
                .findByConversationIdAndStatusIn(
                        conversationId,
                        ACTIVE_STATUSES
                )
                .map(this::toDto)
                .orElse(null);
    }

    @Override
    @Transactional
    public PendingActionDto applyProposal(
            AiConversation conversation,
            AiServiceChatResponse aiResponse
    ) {
        ActionProposalDto proposal = aiResponse.getActionProposal();

        Integer conversationId = conversation.getConversationId();

        if (proposal == null) {

            if (aiResponse.getResponseType()
                    == AiResponseType.ACTION_PROPOSAL) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Missing action proposal"
                );
            }

            return getPendingAction(conversationId);
        }

        if (proposal.getActionType() == null
                || proposal.getPayload() == null
                || !proposal.getPayload().isObject()
                || !proposal.getActionType().name()
                .equals(aiResponse.getIntent().name())
                || aiResponse.getResponseType() == AiResponseType.ANSWER) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid action proposal"
            );
        }

        AiActionHandler handler =
                handlerRegistry.getHandler(proposal.getActionType());

        DraftCheck check = handler.validate(
                proposal.getPayload(),
                conversation
        );

        boolean ready = check.ready()
                && aiResponse.getResponseType()
                == AiResponseType.ACTION_PROPOSAL;

        AiActionStatus newStatus = ready
                ? AiActionStatus.WAITING_CONFIRMATION
                : AiActionStatus.COLLECTING_INFORMATION;

        Optional<AiAction> existing =
                aiActionRepository.findByConversationIdAndStatusIn(
                        conversationId,
                        ACTIVE_STATUSES
                );

        AiAction action;

        if (existing.isPresent()) {

            action = existing.get();

            if (action.getActionType() != proposal.getActionType()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Another action is pending"
                );
            }

            if (!readPayload(action.getPayload())
                    .equals(proposal.getPayload())
                    || action.getStatus() != newStatus) {
                action.setRevision(action.getRevision() + 1);
            }

        } else {

            action = new AiAction();

            action.setConversationId(conversationId);
            action.setActionType(proposal.getActionType());
            action.setRevision(1L);
            action.setCreatedAt(LocalDateTime.now());
        }

        action.setPayload(proposal.getPayload().toString());
        action.setStatus(newStatus);
        action.setUpdatedAt(LocalDateTime.now());

        if (!check.ready()) {
            aiResponse.setResponseType(
                    AiResponseType.CLARIFICATION
            );

            if (aiResponse.getActionProposal() != null
                    && check.message() != null) {
                aiResponse.setContent(check.message());
            }
        }

        return toDto(aiActionRepository.save(action));
    }

    @Override
    @Transactional
    public PendingActionDto confirm(
            UUID actionId,
            Long revision
    ) {
        Integer userId =
                SecurityUtils.getCurrentUserIdLogin();

        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED
            );
        }

        Integer conversationId =
                aiActionRepository.findConversationId(actionId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Action not found"
                                )
                        );

        AiConversation conversation =
                conversationRepository.findOwnedForUpdate(
                        conversationId,
                        userId
                ).orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Action not found"
                        )
                );

        AiAction action = aiActionRepository
                .findByActionIdAndConversationId(
                        actionId,
                        conversationId
                )
                .orElseThrow();

        // Kiểm tra version của bản nháp
        if (!Objects.equals(action.getRevision(), revision)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Action has been modified"
            );
        }

        // Idempotency: không tạo thêm Trip khi đã thực thi
        if (action.getStatus() == AiActionStatus.COMPLETED) {
            return toDto(action);
        }

        if (action.getStatus()
                != AiActionStatus.WAITING_CONFIRMATION) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Action is not ready for confirmation"
            );
        }

        // Tìm Handler tương ứng
        AiActionHandler handler =
                handlerRegistry.getHandler(
                        action.getActionType()
                );

        // Thực thi nghiệp vụ
        Integer tripId = handler.execute(
                readPayload(action.getPayload()),
                conversation
        );

        // Cập nhật Action
        action.setStatus(AiActionStatus.COMPLETED);
        action.setResultTripId(tripId);
        action.setUpdatedAt(LocalDateTime.now());

        aiActionRepository.save(action);

        // Liên kết Conversation với Trip vừa được tạo
        conversation.setTripId(tripId);
        conversation.setUpdatedAt(LocalDateTime.now());

        conversationRepository.save(conversation);

        // Lưu kết quả nghiệp vụ vào lịch sử hội thoại
        aiConversationService.saveMessage(
                conversationId,
                AiMessageRole.ASSISTANT,
                "Chuyến đi đã được tạo thành công!"
        );

        return toDto(action);
    }

    @Override
    @Transactional
    public PendingActionDto cancel(UUID actionId, Long revision) {

        Integer userId = SecurityUtils.getCurrentUserIdLogin();

        // 1. Kiểm tra authentication
        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Unauthenticated"
            );
        }

        // 2. Lấy conversationId từ actionId
        Integer conversationId = aiActionRepository
                .findConversationId(actionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Action not found"
                ));

        // 3. Kiểm tra quyền và khóa conversation
        AiConversation conversation = conversationRepository
                .findOwnedForUpdate(conversationId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conversation not found"
                ));

        // 4. Lấy Action cần hủy
        AiAction action = aiActionRepository
                .findByActionIdAndConversationId(
                        actionId,
                        conversationId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Action not found"
                ));

        // 5. Kiểm tra revision
        if (!Objects.equals(action.getRevision(), revision)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Action has been modified"
            );
        }

        // 6. Nếu Action đã bị hủy, trả lại kết quả hiện tại
        if (action.getStatus() == AiActionStatus.CANCELLED) {
            return toDto(action);
        }

        // 7. Không được hủy Action đã thực thi thành công
        if (action.getStatus() == AiActionStatus.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Completed action cannot be cancelled"
            );
        }

        // 8. Chỉ cho phép hủy Action đang hoạt động
        if (!ACTIVE_STATUSES.contains(action.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Action cannot be cancelled"
            );
        }

        // 9. Cập nhật trạng thái Action
        action.setStatus(AiActionStatus.CANCELLED);
        action.setUpdatedAt(LocalDateTime.now());

        AiAction savedAction = aiActionRepository.save(action);

        // 10. Lưu thông báo vào lịch sử hội thoại
        aiConversationService.saveMessage(
                conversationId,
                AiMessageRole.ASSISTANT,
                "Đã hủy yêu cầu thực hiện nghiệp vụ. "
                        + "Bạn có thể tiếp tục trao đổi với tôi."
        );

        return toDto(savedAction);
    }
}
