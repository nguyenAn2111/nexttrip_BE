package nexttrip.app.domain.payload.request;

import lombok.Data;
import nexttrip.app.common.enums.MemberStatus;
import nexttrip.app.domain.entity.Trip;

@Data
public class UpdateMemberStatusRequest {

    private MemberStatus memberStatus;

    private Integer tripId;
}
