package nexttrip.app.domain.dto;

import lombok.Data;
import nexttrip.app.common.enums.MemberRole;
import nexttrip.app.common.enums.MemberStatus;

@Data
public class MemberStatusDto {

    private Integer id;
    private Integer tripId;
    private Integer userId;
    private MemberStatus memberStatus;
    private MemberRole memberRole;
}
