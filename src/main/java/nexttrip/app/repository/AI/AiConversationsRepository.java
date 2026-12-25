package nexttrip.app.repository.AI;

import nexttrip.app.domain.entity.AI.AiConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface AiConversationsRepository extends JpaRepository<AiConversation, Integer> {

    Optional<AiConversation> findByConversationIdAndUserId(
            Integer conversationId,
            Integer userId
    );

    List<AiConversation> findByUserIdOrderByUpdatedAtDesc(
            Integer userId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT c
    FROM AiConversation c
    WHERE c.conversationId = :conversationId
      AND c.userId = :userId
""")
    Optional<AiConversation> findOwnedForUpdate(
            @Param("conversationId") Integer conversationId,
            @Param("userId") Integer userId
    );
}
