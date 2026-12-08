package nexttrip.app.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nexttrip.app.common.enums.MemberRole;
import nexttrip.app.common.enums.MemberStatus;
import nexttrip.app.domain.dto.MemberStatusDto;
import nexttrip.app.domain.dto.trip.TripViewDto;
import nexttrip.app.domain.entity.Trip;
import nexttrip.app.domain.entity.TripMember;
import nexttrip.app.domain.entity.User;
import nexttrip.app.domain.mapper.MemberStatusMapper;
import nexttrip.app.domain.mapper.trip.TripViewMapper;
import nexttrip.app.domain.payload.request.InviteMemberRequest;
import nexttrip.app.domain.payload.request.UpdateMemberStatusRequest;
import nexttrip.app.repository.TripMemberRepository;
import nexttrip.app.repository.TripRepository;
import nexttrip.app.repository.UserRepository;
import nexttrip.app.service.CompanionService;
import nexttrip.fw.utils.SecurityUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanionServiceImpl implements CompanionService {

    private final TripRepository tripRepository;
    private final TripViewMapper tripViewMapper;
    private final UserRepository userRepository;
    private final TripMemberRepository tripMemberRepository;
    private final MemberStatusMapper memberMapper;

    @Override
    public void updateNumberMember(Integer tripId) {

        Integer count = tripMemberRepository
                .countByTripId_IdAndStatus(
                        tripId,
                        MemberStatus.ACCEPTED
                );

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() ->
                        new RuntimeException("Trip not found")
                );

        trip.setNumberMember(count);

        tripRepository.save(trip);
    }

    @Override
    public List<TripViewDto> getListTripByOwner(){

        Integer userId = SecurityUtils.getCurrentUserIdLogin();
        List<Trip> trips = tripRepository.findByOwnerId(userId);
        return this.tripViewMapper.toDto(trips);
    }

    @Override
    public Integer inviteMember(
            Integer tripId,
            InviteMemberRequest request
    ) {

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() ->
                        new RuntimeException("Trip not found")
                );


        User user;


        if (request.getUserId() != null) {

            user = userRepository.findById(request.getUserId())
                    .orElseThrow(() ->
                            new RuntimeException("User not found")
                    );

        }

        // tìm user bằng số điện thoại
//        else if (request.getPhoneNumber() != null) {
        else if (request.getPhoneNumber() != null
                && !request.getPhoneNumber().isBlank()) {

            user = userRepository.findByPhone(
                    request.getPhoneNumber()
            ).orElseThrow(() ->
                    new RuntimeException("User not found")
            );

        }

        else {
            throw new RuntimeException(
                    "Either userId or phoneNumber is required"
            );
        }


        //Kiem tra da tung moi chua

        List<MemberStatus> statuses = Arrays.asList(
                MemberStatus.ACCEPTED,
                MemberStatus.INVITING
        );

        boolean exists = tripMemberRepository
                .existsByTripIdAndUserIdAndStatusIn(
                        trip,
                        user,
                        statuses
                );

        if (exists) {
            throw new RuntimeException("Đã gửi lời mời rồi");
        }

        //tao loi moi

        TripMember member = new TripMember();

        member.setTripId(trip);
        member.setUserId(user);

        member.setStatus(MemberStatus.INVITING);

        member.setRole(MemberRole.MEMBER);


        tripMemberRepository.save(member);

        updateNumberMember(trip.getId());


        return member.getId();
    }

    @Override
    public List<TripViewDto> getInvitingTrip(Integer userId) {

        List<Trip> trips = tripRepository.findInvitingTripsByUserId(
                userId,
                MemberStatus.INVITING
        );

        return tripViewMapper.toDto(trips);
    }

    @Override
    public List<TripViewDto> getBelongingInvite(){

        Integer userId = SecurityUtils.getCurrentUserIdLogin();
        List<Trip> trips = tripRepository.findInvitingTripsByUserId(userId, MemberStatus.INVITING);
        return tripViewMapper.toDto(trips);
    }

    @Override
    public MemberStatusDto updateMemberStatus(UpdateMemberStatusRequest request){
        Integer userId = SecurityUtils.getCurrentUserIdLogin();


        if (request == null || request.getMemberStatus() == null) {
            throw new IllegalArgumentException("Member status must not be null");
        }

        MemberStatus status = request.getMemberStatus();
        Integer tripId = request.getTripId();

        if (status != MemberStatus.ACCEPTED && status != MemberStatus.REJECTED) {
            throw new IllegalArgumentException("Invalid member status");
        }
        TripMember member = tripMemberRepository.findByTripId_IdAndUserId_Id(tripId, userId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        member.setStatus(status);

        tripMemberRepository.save(member);

        return memberMapper.toDto(member);


    }

    @Override
    public Integer joinTrip(String tripCode){

        Trip trip = tripRepository.findByCode(tripCode)
                .orElseThrow(() ->
                        new RuntimeException("Trip not found")
                );

        Integer userId = SecurityUtils.getCurrentUserIdLogin();

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        //kiem tra da tung tham gia chuyen di hay da duoc moi chua
        List<MemberStatus> statuses = Arrays.asList(
                MemberStatus.ACCEPTED,
                MemberStatus.INVITING
        );

        boolean exists = tripMemberRepository
                .existsByTripIdAndUserIdAndStatusIn(
                        trip,
                        user,
                        statuses
                );

        if (exists) {
            throw new RuntimeException("Bạn đã tham gia chuyến đi rồi");
        }


        TripMember member = new TripMember();

        member.setTripId(trip);
        member.setUserId(user);

        member.setStatus(MemberStatus.ACCEPTED);

        member.setRole(MemberRole.MEMBER);


        tripMemberRepository.save(member);

        updateNumberMember(trip.getId());


        return member.getId();

    }
}
