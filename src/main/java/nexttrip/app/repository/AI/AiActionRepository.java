package nexttrip.app.repository.AI;

import nexttrip.app.common.enums.AI.AiActionStatus;
import nexttrip.app.domain.entity.AI.AiAction;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiActionRepository extends JpaRepository<AiAction, UUID> {


    Optional<AiAction> findByConversationIdAndStatusIn(
            Integer conversationId,
            Collection<AiActionStatus> statuses
    );

    Optional<AiAction> findByActionIdAndConversationId(
            UUID actionId,
            Integer conversationId
    );

    @Query("""
        SELECT a.conversationId
        FROM AiAction a
        WHERE a.actionId = :actionId
    """)
    Optional<Integer> findConversationId(
            @Param("actionId") UUID actionId
    );
}
