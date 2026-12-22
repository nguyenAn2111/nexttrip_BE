package nexttrip.app.domain.entity.AI;

import lombok.Getter;
import lombok.Setter;
import nexttrip.app.common.enums.AI.AiMessageRole;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "ai_message")

public class AiMessage {

    @Id
    @Column(name = "message_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer messageId;

    @Column(name = "conversation_id")
    private Integer conversationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private AiMessageRole role;

    @Column(name = "content")
    private String content;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
