package nexttrip.app.service.AI.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nexttrip.app.client.feign.AI.dto.AiHistoryMessageDto;
import nexttrip.app.common.enums.AI.AiMessageRole;
import nexttrip.app.domain.dto.AI.AiConversationDto;
import nexttrip.app.domain.dto.AI.AiMessageDto;
import nexttrip.app.domain.entity.AI.AiConversation;
import nexttrip.app.domain.entity.AI.AiMessage;
import nexttrip.app.domain.mapper.AI.AiConversationMapper;
import nexttrip.app.domain.mapper.AI.AiMessageMapper;
import nexttrip.app.domain.mapper.AI.HistoryMessagesMapper;
import nexttrip.app.domain.payload.response.AI.HistoryMessageResponse;
import nexttrip.app.repository.AI.AiConversationsRepository;
import nexttrip.app.repository.AI.AiMessageRepository;
import nexttrip.app.service.AI.AiConversationService;
import nexttrip.fw.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.persistence.criteria.CriteriaBuilder;
import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AiConversationServiceImpl implements AiConversationService {

    @Value("${nexttrip.ai.conversation.history-limit:10}")
    private int historyLimit;

    private final AiConversationsRepository aiConversationsRepository;
    private final AiMessageRepository aiMessageRepository;
    private final AiConversationMapper aiConversationMapper;
    private final AiMessageMapper aiMessageMapper;
    private final HistoryMessagesMapper historyMessagesMapper;

    //createConversation
    @Override
    public AiConversationDto createConversation (String message){

        Integer userId = SecurityUtils.getCurrentUserIdLogin();

        AiConversation conversation = new AiConversation();

        conversation.setUserId(userId);

        String title = message.substring(0, Math.min(message.length(), 50));

        conversation.setTitle(title);

        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());

        this.aiConversationsRepository.save(conversation);

        return aiConversationMapper.toDto(conversation);
    }
    //Ham get list cac conversation thuoc ve owner

    @Override
    public List<AiConversationDto> getOwnedConversations (){
        Integer userId = SecurityUtils.getCurrentUserIdLogin();

        List<AiConversation> conversations = aiConversationsRepository.findByUserIdOrderByUpdatedAtDesc(userId);

        return  aiConversationMapper.toDto(conversations);

    }


    //getCurrentConversation hien tai: conversation ma neu nhu conversation_id khac null thi se tim thay
    @Override
    public AiConversationDto getCurrentConversation (Integer conversationId) {

        Integer userId = SecurityUtils.getCurrentUserIdLogin();

        if (userId == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Unauthenticated");
        }

        AiConversation conversation = this.aiConversationsRepository.findByConversationIdAndUserId(conversationId, userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,"Conversation not found")
        );

        return aiConversationMapper.toDto(conversation);

    }

    //getHisttoryMessageLimit
    @Override
    public List<AiHistoryMessageDto> getRecentHistory(Integer conversationId){
        Pageable pageable = PageRequest.of(0, historyLimit);

        List<AiMessage> messages = new ArrayList<>(
                aiMessageRepository
                        .findByConversationIdOrderByMessageIdDesc(
                                conversationId,
                                pageable
                        )
        );

        Collections.reverse(messages);

        return messages.stream()
                .map(message -> new AiHistoryMessageDto(
                        message.getRole()
                                .name()
                                .toLowerCase(Locale.ROOT),
                        message.getContent()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<HistoryMessageResponse> getHistoryMessages(Integer conversationId){

        Integer userId = SecurityUtils.getCurrentUserIdLogin();

        if (userId == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED
            );
        }

        aiConversationsRepository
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
        List<AiMessage> response = this.aiMessageRepository.findByConversationIdOrderByMessageIdAsc(conversationId);
        return historyMessagesMapper.toDto(response);
//        var dtos = historyMessagesMapper.toDto(response);
//        log.info("Mapped DTOS: {}", dtos);
//        return dtos;
    }



    //save message from FE to db (user)
    @Override
    @Transactional
    public AiMessageDto saveMessage(Integer conversationId, AiMessageRole role, String content){
        AiMessage message = new AiMessage();

        message.setConversationId(conversationId);
        message.setRole(role);
        message.setContent(content);
        message.setCreatedAt(LocalDateTime.now());

        AiMessage saved = aiMessageRepository.save(message);

        updateConversationTime(conversationId);

        return aiMessageMapper.toDto(saved);

    }

    //updateConversationTime
    @Override
    @Transactional
    public void updateConversationTime(Integer conversationId){
        AiConversation conversation = aiConversationsRepository.findById(conversationId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,"Conversation not found"));

        conversation.setUpdatedAt(LocalDateTime.now());
        aiConversationsRepository.save(conversation);
    }

    //call API tu AI service

    //get response

    //luu response vao db

}
