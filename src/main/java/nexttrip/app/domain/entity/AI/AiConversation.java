package nexttrip.app.domain.entity.AI;

import lombok.Getter;
import lombok.Setter;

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
}
