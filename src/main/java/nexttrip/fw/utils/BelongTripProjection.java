package nexttrip.fw.utils;

import nexttrip.app.common.enums.MemberRole;
import nexttrip.app.domain.entity.Trip;

public interface BelongTripProjection {
    Trip getTrip();
    MemberRole getCurrentUserRole();
}
