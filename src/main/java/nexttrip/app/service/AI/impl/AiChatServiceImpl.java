package nexttrip.app.service.AI.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nexttrip.app.client.feign.AI.AiClient;
import nexttrip.app.client.feign.AI.dto.AiHistoryMessageDto;
import nexttrip.app.client.feign.AI.request.AiServiceChatRequest;
import nexttrip.app.client.feign.AI.response.AiServiceChatResponse;
import nexttrip.app.common.enums.AI.AiMessageRole;
import nexttrip.app.domain.dto.AI.*;
import nexttrip.app.domain.entity.AI.AiConversation;
import nexttrip.app.domain.payload.request.AI.AiChatRequest;
import nexttrip.app.domain.payload.response.AI.AiChatResponse;
import nexttrip.app.repository.AI.AiActionRepository;
import nexttrip.app.repository.AI.AiConversationsRepository;
import nexttrip.app.repository.AI.AiMessageRepository;
import nexttrip.app.service.AI.AiActionService;
import nexttrip.app.service.AI.AiChatService;
import nexttrip.app.service.AI.AiConversationContextService;
import nexttrip.app.service.AI.AiConversationService;
import nexttrip.app.service.AI.action.QuickActionService;
import nexttrip.fw.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
//@RequiredArgsConstructor
@Slf4j
public class AiChatServiceImpl implements AiChatService {

    @Value("${nexttrip.ai.conversation.history-limit:10}")
    private int historyLimit;

//    @Value("${nexttrip.ai.internal-token")


    private final AiConversationsRepository aiConversationsRepository;
    private final AiMessageRepository aiMessageRepository;


    private final AiConversationService aiConversationService;
    private final AiClient aiClient;
    private final String internalToken;
    private final AiActionRepository aiActionRepository;
    private final AiActionService aiActionService;
    private final QuickActionService quickActionService;
    private final AiConversationContextService aiConversationContextService;

    public AiChatServiceImpl(
            AiConversationsRepository aiConversationsRepository,
            AiMessageRepository aiMessageRepository,
            AiConversationService aiConversationService,
            AiClient aiClient,
            AiActionRepository aiActionRepository, AiActionService aiActionService, QuickActionService quickActionService,
            AiConversationContextService aiConversationContextService,
            @Value("${partner.ai.internal-token}") String internalToken
)
    {
        this.aiConversationsRepository = aiConversationsRepository;
        this.aiMessageRepository = aiMessageRepository;
        this.aiConversationService = aiConversationService;
        this.aiClient = aiClient;
        this.internalToken = internalToken;
        this.aiActionRepository = aiActionRepository;
        this.aiActionService = aiActionService;
        this.quickActionService = quickActionService;
        this.aiConversationContextService = aiConversationContextService;

    }

    //tich hop cac ham  da implement lai de tao thanh 1 workflow hoan chinh

    @Override
    @Transactional
    public AiChatResponse chat(AiChatRequest request){

        //Lay current user
        Integer userId = SecurityUtils.getCurrentUserIdLogin();

        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED
            );
        }

        //kiem tra conversation ton tai
        AiConversationDto conversation;

        if(request.getConversationId() == null){
            conversation = aiConversationService.createConversation(request.getMessage());}
        else {
            conversation = aiConversationService.getCurrentConversation(request.getConversationId());
        }

        Integer conversationId = conversation.getConversationId();


        //Khoa conversation truoc khi thao tac
        AiConversation lockedConversation =
                aiConversationsRepository.findOwnedForUpdate(
                        conversationId,
                        userId
                ).orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Conversation not found"
                        )
                );

        //Lay history message truoc khi luu message moi
        List<AiHistoryMessageDto> history = aiConversationService.getRecentHistory(conversationId);

        //Lay pending action
        PendingActionDto pendingAction = aiActionService.getPendingAction(conversationId);

        //Luu message cua USER
        aiConversationService.saveMessage(conversationId, AiMessageRole.USER, request.getMessage());

        //Build request chuyen sang AI service
        AiServiceChatRequest aiRequest = new AiServiceChatRequest();

        aiRequest.setConversationId(conversationId);
        aiRequest.setMessage(request.getMessage());
        aiRequest.setIntentHint(request.getIntentHint());
        aiRequest.setHistory(history);
        aiRequest.setPendingAction(pendingAction);

        //lay context da luu cua conversation
        aiRequest.setContext(
                aiConversationContextService.getContext(
                        lockedConversation
                )
        );

        //Goi API chat tu AI service
        AiServiceChatResponse aiResponse;
        try{
               aiResponse = aiClient.chat(internalToken, aiRequest);}
        catch (Exception ex){
            log.error("Failed to call AI service for conversationId={}", conversationId, ex);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Dịch vụ AI hiện không khả dụng, vui lòng thử lại sau."
            );
        }


        //Validate response
        if (aiResponse == null
                || aiResponse.getIntent() == null
                || aiResponse.getResponseType() == null
                || aiResponse.getContent() == null
                || aiResponse.getContent().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid AI response"
            );
        }

        // 1. Cập nhật Conversation Context
        aiConversationContextService.applyPatch(
                lockedConversation,
                aiResponse.getContextPatch()
        );

        // 2. Lưu intent gần nhất
        lockedConversation.setLastIntent(
                aiResponse.getIntent()
        );

        // 3. Xử lý Action Proposal
        aiActionService.applyProposal(
                lockedConversation,
                aiResponse
        );


//        PendingActionDto updatedAction = aiActionService.applyProposal(lockedConversation, aiResponse);

        //Luu message cua AI
        AiMessageDto aiMessage = aiConversationService.saveMessage(conversationId, AiMessageRole.ASSISTANT, aiResponse.getContent());



        // Lấy Pending Action thực tế sau khi applyProposal
        PendingActionDto currentPendingAction =
                aiActionService.getPendingAction(conversationId);

        //Xu ly quick actions
        QuickActionContext quickActionContext =
              quickActionService.buildQuickActionContext(
                        lockedConversation,
                        currentPendingAction,
                      userId
                );

        List<QuickActionDto> quickActions =
                quickActionService.resolve(quickActionContext);

        //Build Response
        AiChatResponse response = new AiChatResponse();

        response.setConversationId(conversationId);
        response.setMessageId(aiMessage.getMessageId());

        response.setIntent(aiResponse.getIntent());
        response.setResponseType(aiResponse.getResponseType());
        response.setContent(aiResponse.getContent());

//        response.setPendingAction(updatedAction);
        response.setPendingAction(currentPendingAction);
        response.setQuickActions(quickActions);

        response.setCreatedAt(LocalDateTime.now());

        return response;
    }



}