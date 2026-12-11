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
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    @Override
    public void updateNumberMember(Integer tripId) {

        Integer count_except_owner = tripMemberRepository
                .countByTripId_IdAndStatus(
                        tripId,
                        MemberStatus.ACCEPTED
                );

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy chuyến đi")
                );

        trip.setNumberMember(count_except_owner + 1);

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
                        new RuntimeException("Không tìm thấy chuyến đi")
                );


        User user;


        if (request.getUserName() != null) {

            user = userRepository.findByUsername(request.getUserName())
                    .orElseThrow(() ->
                            new RuntimeException("Không tìm thấy người dùng" )
                    );

        }

        // tìm user bằng số điện thoại
//        else if (request.getPhoneNumber() != null) {
        else if (request.getPhoneNumber() != null
                && !request.getPhoneNumber().isBlank()) {

            user = userRepository.findByPhone(
                    request.getPhoneNumber()
            ).orElseThrow(() ->
                    new RuntimeException("Không tìm thấy người dùng")
            );

        }

        else {
            throw new RuntimeException(
                    "Either userId or phoneNumber is required"
            );
        }

        //kiem tra nguoi duoc moi co phai la owner ko
        if (trip.getOwnerId().equals(user.getId())) {
            throw new RuntimeException("Không thể gửi lời mời cho người tạo chuyến đi");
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
            throw new RuntimeException("Lỗi: Đã tồn tại lời mời tới thành viên!");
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

//    @Override
//    public MemberStatusDto updateMemberStatus(UpdateMemberStatusRequest request){
//        Integer userId = SecurityUtils.getCurrentUserIdLogin();
//
//        if (request == null || request.getMemberStatus() == null) {
//            throw new IllegalArgumentException("Member status must not be null");
//        }
//
//        MemberStatus newStatus = request.getMemberStatus();
//        Integer tripId = request.getTripId();
//
//        if (newStatus != MemberStatus.ACCEPTED && newStatus != MemberStatus.REJECTED) {
//            throw new IllegalArgumentException("Invalid member status");
//        }
//        TripMember member = tripMemberRepository.findByTripId_IdAndUserId_Id(tripId, userId)
//                .orElseThrow(() -> new RuntimeException("Member not found"));
//
//        //kiem tra trang thai hien tai
//        MemberStatus currentStatus = member.getStatus();
//
//        if (currentStatus == MemberStatus.ACCEPTED
//                && newStatus == MemberStatus.REJECTED) {
//            throw new RuntimeException(
//                    "Accepted member cannot change status to rejected"
//            );
//        }
//
//        member.setStatus(newStatus);
//
//        tripMemberRepository.save(member);
//
//        updateNumberMember(tripId);
//
//        return memberMapper.toDto(member);
//
//
//    }
@Override
@Transactional
public MemberStatusDto updateMemberStatus(
        UpdateMemberStatusRequest request
) {
    Integer userId = SecurityUtils.getCurrentUserIdLogin();

    if (request == null || request.getMemberStatus() == null) {
        throw new IllegalArgumentException(
                "Member status must not be null"
        );
    }

    MemberStatus newStatus = request.getMemberStatus();
    Integer tripId = request.getTripId();

    if (newStatus != MemberStatus.ACCEPTED
            && newStatus != MemberStatus.REJECTED) {
        throw new IllegalArgumentException("Invalid member status");
    }

    // Lấy tất cả bản ghi của user trong trip
    List<TripMember> members =
            tripMemberRepository
                    .findAllByTripId_IdAndUserId_IdOrderByIdAsc(
                            tripId,
                            userId
                    );

    if (members.isEmpty()) {
        throw new RuntimeException("Member not found");
    }

    // Giữ lại bản ghi đầu tiên
    TripMember member = members.get(0);

    // Cập nhật trạng thái mới
    member.setStatus(newStatus);

    // Xóa những bản ghi trùng
    if (members.size() > 1) {
        List<TripMember> duplicateMembers =
                members.subList(1, members.size());

        tripMemberRepository.deleteAll(duplicateMembers);
    }

    tripMemberRepository.save(member);

    // Cập nhật số lượng thành viên
    updateNumberMember(tripId);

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

        //kiem tra current user co phai la chuyen di cua tripCOde muon tham gia ko
        if (trip.getOwnerId().equals(user.getId())) {
            throw new RuntimeException("Bạn là người tạo chuyến đi này, không cần tham gia");
        }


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

    @Override
    public Boolean leaveTrip (Integer tripId){

        Integer userId = SecurityUtils.getCurrentUserIdLogin();

        TripMember member = tripMemberRepository.findByTripIdIdAndUserIdIdAndStatus(tripId, userId, MemberStatus.ACCEPTED).orElseThrow(() ->
                new RuntimeException("Không tìm thấy chuyến đi và thành viên")
        );

        tripMemberRepository.delete(member);

        updateNumberMember(tripId);

        return true;

    }
}
