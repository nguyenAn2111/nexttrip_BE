package nexttrip.app.service.AI.action.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import nexttrip.app.common.enums.AI.AiActionType;
import nexttrip.app.domain.dto.AI.CreateTripDraft;

import nexttrip.app.domain.entity.AI.AiConversation;
import nexttrip.app.domain.payload.request.CreateTripRequest;
import nexttrip.app.service.AI.action.AiActionHandler;
import nexttrip.app.service.AI.action.DraftCheck;
import nexttrip.app.service.TripService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CreateTripActionHandler implements AiActionHandler {

    private final TripService tripService;

    private final ObjectMapper objectMapper;


    @Override
    public AiActionType getType() {
        return AiActionType.CREATE_TRIP;
    }

    private CreateTripDraft parseDraft (JsonNode payload){
        try {
            return objectMapper.treeToValue(
                    payload, CreateTripDraft.class
            );
        } catch (JsonProcessingException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid create trip draft",
                    ex
            );
        }
    }

    @Override
    public DraftCheck validate(
            JsonNode payload,
            AiConversation conversation
    ) {
        CreateTripDraft draft = parseDraft(payload);

        if (conversation.getTripId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Conversation already belongs to a trip"
            );
        }

        if (draft == null) {
            return new DraftCheck(false, "Thiếu thông tin chuyến đi.");
        }

        if (draft.getDestination() == null
                || draft.getDestination().isBlank()) {
            return new DraftCheck(false, "Bạn muốn đi đâu?");
        }

        if (draft.getStartDate() == null) {
            return new DraftCheck(false, "Bạn muốn bắt đầu chuyến đi vào ngày nào?");
        }

        if (draft.getEndDate() == null
                && draft.getDurationDays() == null) {
            return new DraftCheck(false, "Bạn dự định đi bao nhiêu ngày?");
        }

        if (draft.getDurationDays() != null
                && draft.getDurationDays() <= 0) {
            return new DraftCheck(false, "Số ngày phải lớn hơn 0.");
        }

        if (draft.getEndDate() != null
                && draft.getEndDate().isBefore(draft.getStartDate())) {
            return new DraftCheck(
                    false,
                    "Ngày kết thúc không hợp lệ."
            );
        }

        if (draft.getEndDate() != null
                && draft.getDurationDays() != null) {

            long actualDays = ChronoUnit.DAYS.between(
                    draft.getStartDate(),
                    draft.getEndDate()
            ) + 1;

            if (actualDays != draft.getDurationDays()) {
                return new DraftCheck(
                        false,
                        "Số ngày và khoảng thời gian chuyến đi không khớp."
                );
            }
        }

        return new DraftCheck(true, null);
    }

    @Override
    public Integer execute(
            JsonNode payload,
            AiConversation conversation
    ) {
        DraftCheck check = validate(payload, conversation);

        if (!check.ready()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    check.message()
            );
        }

        CreateTripDraft draft = parseDraft(payload);

        LocalDate endDate = draft.getEndDate();

        if (endDate == null) {
            endDate = draft.getStartDate().plusDays(
                    draft.getDurationDays() - 1L
            );
        }

        CreateTripRequest request = new CreateTripRequest();

        request.setDestination(draft.getDestination());

        request.setTitle(
                draft.getTitle() == null
                        || draft.getTitle().isBlank()
                        ? "Du lịch " + draft.getDestination()
                        : draft.getTitle()
        );

        request.setDescription(draft.getDescription());
        request.setStart_date(draft.getStartDate());
        request.setEnd_date(endDate);

        request.setCode(
                UUID.randomUUID().toString()
                        .replace("-", "")
                        .substring(0, 8)
                        .toUpperCase(Locale.ROOT)
        );

        request.setImage(null);

        return tripService.createTrip(request);
    }

}
