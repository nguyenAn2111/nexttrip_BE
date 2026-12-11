package nexttrip.app.service;

import nexttrip.app.domain.dto.MemberStatusDto;
import nexttrip.app.domain.dto.trip.TripViewDto;
import nexttrip.app.domain.payload.request.InviteMemberRequest;
import nexttrip.app.domain.payload.request.UpdateMemberStatusRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CompanionService {

    void updateNumberMember(Integer tripId);


    List<TripViewDto> getListTripByOwner();

    Integer inviteMember(Integer tripId, InviteMemberRequest request);

    Integer joinTrip(String tripCode);

    Boolean leaveTrip(Integer tripId);

    List<TripViewDto> getInvitingTrip(Integer userId);

    List<TripViewDto> getBelongingInvite();

    MemberStatusDto updateMemberStatus(UpdateMemberStatusRequest request);
}
