package nexttrip.app.repository.AI;

import nexttrip.app.domain.entity.AI.AiConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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
}
