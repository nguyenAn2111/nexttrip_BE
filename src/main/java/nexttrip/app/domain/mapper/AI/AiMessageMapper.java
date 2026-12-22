package nexttrip.app.domain.mapper.AI;

import nexttrip.app.domain.dto.AI.AiMessageDto;
import nexttrip.app.domain.entity.AI.AiMessage;
import nexttrip.fw.mapper.EntityMapper;
import org.mapstruct.Mapper;

import javax.persistence.Column;
import java.util.List;

@Mapper(componentModel = "spring")
public interface AiMessageMapper extends EntityMapper<AiMessageDto, AiMessage> {

    AiMessageDto toDto(AiMessage aiMessage);
    List<AiMessageDto> toDto(List<AiMessage> aiMessages);

}
