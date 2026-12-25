package nexttrip.app.domain.entity.AI;

import lombok.Getter;
import lombok.Setter;
import nexttrip.app.common.enums.AI.AiActionStatus;
import nexttrip.app.common.enums.AI.AiActionType;

import javax.persistence.*;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "ai_action")
public class AiAction {

    @Id
    @Column(name = "action_id")
    private UUID actionId =  UUID.randomUUID();



    @Column(name = "conversation_id", nullable = false)
    private Integer conversationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private AiActionType actionType;

    //Trang thai xu ly hien tai
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AiActionStatus status;

    //Du lieu ban nhap duoi dang Json
    @Column(name = "payload", columnDefinition = "TEXT")
    private String payload;

    @Column(name = "revision", nullable = false)
    private Long revision;

    @Column(name ="result_trip_id")
    private Integer resultTripId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
