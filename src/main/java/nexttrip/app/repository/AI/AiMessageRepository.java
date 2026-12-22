package nexttrip.app.repository.AI;

import nexttrip.app.domain.entity.AI.AiMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public interface AiMessageRepository extends JpaRepository<AiMessage, Integer> {

    List<AiMessage> findByConversationIdOrderByMessageIdDesc(
            Integer conversationId,
           Pageable pageable
    );

    List<AiMessage> findByConversationIdOrderByMessageIdAsc(
            Integer conversationId
    );
}
