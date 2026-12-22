package nexttrip.app.domain.mapper.AI;

import nexttrip.app.domain.dto.AI.AiMessageDto;
import nexttrip.app.domain.entity.AI.AiMessage;
import nexttrip.app.domain.payload.response.AI.HistoryMessageResponse;
import nexttrip.fw.mapper.EntityMapper;
import org.mapstruct.Mapper;
import org.w3c.dom.Entity;

import java.util.List;

@Mapper(componentModel = "spring")
public interface HistoryMessagesMapper extends EntityMapper<HistoryMessageResponse, AiMessage> {
    List<HistoryMessageResponse> toDto(List<AiMessage> aiMessages);
}
