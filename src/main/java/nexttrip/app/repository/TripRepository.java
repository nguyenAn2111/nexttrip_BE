package nexttrip.app.repository;

import org.springframework.data.repository.query.Param;
import nexttrip.app.common.enums.MemberStatus;
import nexttrip.app.common.enums.TripStatus;
import nexttrip.app.domain.dto.trip.TripViewDto;
import nexttrip.app.domain.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Integer>, JpaSpecificationExecutor<Trip> {

    List<Trip> findByStatusIn(List<TripStatus> statuses);
    List<Trip> findByOwnerId(Integer ownerId);

    Optional<Trip> findByCode(String code);

    @Query("""
    SELECT t
    FROM Trip t
    JOIN TripMember tm ON tm.tripId.id = t.id
    WHERE t.ownerId <> :userId
    AND tm.userId.id = :userId
    AND tm.status = :status
""")
    List<Trip> findInvitingTripsByUserId(
            @Param("userId") Integer userId,
            @Param("status") MemberStatus status
    );



    @Query("""
    SELECT DISTINCT t
    FROM Trip t
    LEFT JOIN TripMember tm 
    ON tm.tripId.id = t.id
    AND tm.userId.id = :userId
    WHERE
        (
            t.ownerId = :userId
            AND t.status IN :statuses
        )
        OR
        (
            tm.userId.id = :userId
            AND tm.status = :memberStatus
        )
""")
    List<Trip> findBelongTrips(
            @Param("userId") Integer userId,
            @Param("statuses") List<TripStatus> statuses,
            @Param("memberStatus") MemberStatus memberStatus
    );


    //lay danh sach trip thuoc current user
    @Query("""
    SELECT DISTINCT t
    FROM Trip t
    JOIN TripMember tm ON tm.tripId.id = t.id
    WHERE t.ownerId = :userId
      OR ( tm.userId.id = :userId AND tm.status = :status )
""")
    List<Trip> findBelongTripsByUserId(
            @Param("userId") Integer userId,
            @Param("status") MemberStatus status
    );



}
