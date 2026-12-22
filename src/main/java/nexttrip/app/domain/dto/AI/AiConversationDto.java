package nexttrip.app.domain.dto.AI;

import lombok.Data;

@Data
public class AiConversationDto {

    private Integer conversationId;
    private Integer userId;
    private Integer tripId;
    private String title;
    private String createdAt;
    private String updatedAt;
}
