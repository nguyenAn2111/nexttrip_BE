package nexttrip.app.common.enums.AI;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum QuickActionType {

    SUGGEST_DESTINATION("Gợi ý điểm đến", "map-pin"),

    DESTINATION_INFORMATION("Tìm hiểu điểm đến","information"),

    CREATE_TRIP("Tạo chuyến đi", "plus-circle"),

    SUGGEST_ITINERARY("Gợi ý lịch trình", "calendar"),

    CREATE_ITINERARY("Tạo lịch trình", "calendar-plus"),

    SUGGEST_BUDGET("Dự tính chi phí", "wallet"),

    SUGGEST_HOTEL("Gợi ý nơi lưu trú", "hotel"),

    SUGGEST_RESTAURANT("Gợi ý nhà hàng", "utensils"),

    CREATE_FINANCE("Tạo dự toán tài chính","finance"),

    UPDATE_TRIP("Cập nhật chuyến đi", "edit");

//    INVITE_MEMBER("Mời bạn đồng hành", "users");

    private final String label;
    private final String icon;

}
