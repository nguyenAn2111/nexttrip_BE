package nexttrip.app.domain.mapper.AI;

import nexttrip.app.domain.dto.AI.AiConversationDto;
import nexttrip.app.domain.entity.AI.AiConversation;
import nexttrip.fw.mapper.EntityMapper;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AiConversationMapper extends EntityMapper<AiConversationDto, AiConversation> {
    AiConversationDto toDto(AiConversation aiConversation);
    List<AiConversationDto> toDto(List<AiConversation> aiConversations);
}
