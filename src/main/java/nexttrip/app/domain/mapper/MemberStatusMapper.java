package nexttrip.app.domain.mapper;


import nexttrip.app.domain.dto.MemberStatusDto;
import nexttrip.app.domain.entity.TripMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MemberStatusMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "tripId", source = "tripId.id")
    @Mapping(target = "userId", source = "userId.id")
    @Mapping(target = "memberStatus", source = "status")
    @Mapping(target = "memberRole", source = "role")
    MemberStatusDto toDto(TripMember entity);

}
