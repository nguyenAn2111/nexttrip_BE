package nexttrip.app.repository;

import nexttrip.app.common.enums.MemberStatus;
import nexttrip.app.domain.entity.Trip;
import nexttrip.app.domain.entity.TripMember;
import nexttrip.app.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripMemberRepository extends JpaRepository<TripMember, Integer> ,JpaSpecificationExecutor<TripMember>{

    boolean existsByTripIdAndUserId(
            Trip trip,
            User user
    );

    Integer countByTripId_IdAndStatus(
            Integer tripId,
            MemberStatus status
    );

    Optional<TripMember> findByTripId_IdAndUserId_Id(Integer tripIdId, Integer userIdId);

    List<TripMember> findAllByTripId_IdAndUserId_IdOrderByIdAsc(
            Integer tripId,
            Integer userId
    );
    boolean existsByTripIdAndUserIdAndStatusIn(
            Trip trip,
            User user,
            List<MemberStatus> statuses
    );

    Optional<TripMember> findByTripIdIdAndUserIdIdAndStatus(
            Integer tripId,
            Integer userId,
            MemberStatus status
    );



}
