package nexttrip.app.domain.entity.AI;

import lombok.Getter;
import lombok.Setter;
import nexttrip.app.common.enums.AI.AiIntent;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "ai_conversation")
public class AiConversation {
    @Id
    @Column(name = "conversation_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer conversationId;


    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "trip_id", nullable = true)
    private Integer tripId;

    @Column(name = "title")
    private String title;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "context_json", columnDefinition = "TEXT")
    private String contextJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "last_intent")
    private AiIntent lastIntent;
}
