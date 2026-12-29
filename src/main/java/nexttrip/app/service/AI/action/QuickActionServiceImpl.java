package nexttrip.app.service.AI.action;

import lombok.RequiredArgsConstructor;
import nexttrip.app.client.feign.AI.response.AiServiceChatResponse;
import nexttrip.app.common.enums.AI.AiActionStatus;
import nexttrip.app.common.enums.AI.QuickActionType;
import nexttrip.app.domain.dto.AI.AiConversationContextDto;
import nexttrip.app.domain.dto.AI.PendingActionDto;
import nexttrip.app.domain.dto.AI.QuickActionContext;
import nexttrip.app.domain.dto.AI.QuickActionDto;
import nexttrip.app.domain.entity.AI.AiConversation;
import nexttrip.app.domain.entity.Finance;
import nexttrip.app.domain.entity.Trip;
import nexttrip.app.repository.FinanceRepository;
import nexttrip.app.repository.ItineraryRepository;
import nexttrip.app.repository.TripRepository;
import nexttrip.app.service.AI.AiConversationContextService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class QuickActionServiceImpl implements QuickActionService {

    private final AiConversationContextService
            aiConversationContextService;

    private final TripRepository tripRepository;

    private final ItineraryRepository itineraryRepository;

    private final FinanceRepository financeRepository;

//    @Override
//    public List<QuickActionDto> resolve(QuickActionContext context){
//
//        List<QuickActionType> actions = new ArrayList<>();
//
//        // Case 1: Đang chờ xác nhận nghiệp vụ
//        if (context.isHasPendingAction()) {
//            return Collections.emptyList();
//        }
//
//        // Case 2: Chưa có chuyến đi
//        if (context.getTripId() == null ) {
//
//            if (!StringUtils.hasText(context.getDestination())) {
//
//                actions.add(QuickActionType.SUGGEST_DESTINATION);
//                actions.add(QuickActionType.CREATE_TRIP);
//
//            } else {
//
//                actions.add(QuickActionType.CREATE_TRIP);
//                actions.add(QuickActionType.SUGGEST_ITINERARY);
//                actions.add(QuickActionType.SUGGEST_BUDGET);
//            }
//
//        } else {
//
//            // Case 3: Đã có chuyến đi
//
//            if (!context.isHasItinerary()) {
//
//                if (context.isCanModifyTrip()) {
//                    actions.add(QuickActionType.CREATE_ITINERARY);
//                } else {
//                    actions.add(QuickActionType.SUGGEST_ITINERARY);
//                }
//            }
//
//            if (!context.isHasFinanceEstimate()) {
//                actions.add(QuickActionType.SUGGEST_BUDGET);
//            }
//
//            actions.add(QuickActionType.SUGGEST_HOTEL);
//            actions.add(QuickActionType.SUGGEST_RESTAURANT);
//        }
//
//        return actions.stream()
//                .map(this::toDto)
//                .toList();
//    }

    @Override
    public List<QuickActionDto> resolve(QuickActionContext context) {

        // Case 1: Đang có Pending Action
        if (context.isHasPendingAction()) {
            return Collections.emptyList();
        }

        List<QuickActionType> actions;

        // Case 2: Chưa có chuyến đi
        if (context.getTripId() == null) {

            actions = resolveWithoutTrip(context);

        } else {

            // Case 3: Đã có chuyến đi
            actions = resolveWithTrip(context);
        }

        return actions.stream()
                .distinct()
                .limit(4)
                .map(this::toDto)
                .toList();
    }

    private List<QuickActionType> resolveWithoutTrip(
            QuickActionContext context) {

//        String intent = context.getCurrentIntent();
//
//        if (intent == null) {
//            return List.of(
//                    QuickActionType.SUGGEST_DESTINATION,
//                    QuickActionType.CREATE_TRIP
//            );
//        }
//
//        return switch (intent) {
//
//            case "SUGGEST_DESTINATION" -> List.of(
//                    QuickActionType.CREATE_TRIP,
//                    QuickActionType.SUGGEST_DESTINATION
//            );
//
//            case "SUGGEST_ITINERARY" -> List.of(
//                    QuickActionType.CREATE_TRIP,
//                    QuickActionType.SUGGEST_BUDGET,
//                    QuickActionType.SUGGEST_HOTEL
//            );
//
//            case "SUGGEST_BUDGET" -> List.of(
//                    QuickActionType.CREATE_TRIP,
//                    QuickActionType.SUGGEST_ITINERARY
//            );
//
//            case "CREATE_TRIP" -> List.of();
//
//            default -> {
//
//                if (StringUtils.hasText(context.getDestination())) {
//
//                    yield List.of(
//                            QuickActionType.CREATE_TRIP,
//                            QuickActionType.SUGGEST_ITINERARY,
//                            QuickActionType.SUGGEST_BUDGET
//                    );
//                }
//
//                yield List.of(
//                        QuickActionType.SUGGEST_DESTINATION,
//                        QuickActionType.CREATE_TRIP
//                );
//            }
//        };
        List<QuickActionType> actions = new ArrayList<>();

        if (!StringUtils.hasText(context.getDestination())) {

            actions.add(QuickActionType.SUGGEST_DESTINATION);
            actions.add(QuickActionType.CREATE_TRIP);

            return actions;
        }

        // Đã lựa chọn được destination
        actions.add(QuickActionType.CREATE_TRIP);
        actions.add(QuickActionType.SUGGEST_ITINERARY);
        actions.add(QuickActionType.SUGGEST_BUDGET);
        actions.add(QuickActionType.SUGGEST_HOTEL);

        // Hạn chế lặp lại Quick Actions
        String intent = context.getCurrentIntent();

        if ("SUGGEST_ITINERARY".equals(intent)) {

            actions.remove(QuickActionType.SUGGEST_ITINERARY);

        } else if ("SUGGEST_BUDGET".equals(intent)) {

            actions.remove(QuickActionType.SUGGEST_BUDGET);

        } else if ("SUGGEST_HOTEL".equals(intent)) {

            actions.remove(QuickActionType.SUGGEST_HOTEL);
        }

        return actions;
    }

    private List<QuickActionType> resolveWithTrip(
            QuickActionContext context) {

//        List<QuickActionType> actions = new ArrayList<>();
//
//        if (!context.isHasItinerary()) {
//
//            if (context.isCanModifyTrip()) {
//                actions.add(QuickActionType.CREATE_ITINERARY);
//            } else {
//                actions.add(QuickActionType.SUGGEST_ITINERARY);
//            }
//        }
//
//        if (!context.isHasFinanceEstimate()) {
//            actions.add(QuickActionType.SUGGEST_BUDGET);
//        }
//
//        actions.add(QuickActionType.SUGGEST_HOTEL);
//        actions.add(QuickActionType.SUGGEST_RESTAURANT);
//
//        return actions;
        List<QuickActionType> actions = new ArrayList<>();

        if (!context.isHasItinerary()) {

            actions.add(QuickActionType.SUGGEST_ITINERARY);
        }

//        if (!context.isHasItinerary()) {
//
//            if (context.isCanModifyTrip()) {
//
//                actions.add(QuickActionType.CREATE_ITINERARY);
//
//            } else {
//
//                actions.add(QuickActionType.SUGGEST_ITINERARY);
//            }
//        }

        if (!context.isHasFinanceEstimate()) {

            actions.add(QuickActionType.SUGGEST_BUDGET);
        }

        actions.add(QuickActionType.SUGGEST_HOTEL);
        actions.add(QuickActionType.SUGGEST_RESTAURANT);

        return actions;
    }

    private QuickActionDto toDto(QuickActionType type) {

        return QuickActionDto.builder()
                .intent(type.name())
                .label(type.getLabel())
                .icon(type.getIcon())
                .build();
    }

//    @Override
//    public QuickActionContext buildQuickActionContext(
//            AiConversation conversation,
//            AiServiceChatResponse aiResponse,
//            PendingActionDto pendingAction
//    ) {
//
//        return QuickActionContext.builder()
//                .currentIntent(aiResponse.getIntent().toString())
//                .responseType(aiResponse.getResponseType().toString())
//                .hasPendingAction(pendingAction != null)
//                .build();
//    }

    @Override
    public QuickActionContext buildQuickActionContext(
            AiConversation conversation,
            PendingActionDto pendingAction,
            Integer userId
    ) {

        // 1. Lấy Conversation Context
        AiConversationContextDto aiContext =
                aiConversationContextService.getContext(conversation);

        Integer tripId = conversation.getTripId();

        String destination = aiContext.getDestination();

        boolean hasItinerary = false;
        boolean hasFinanceEstimate = false;
        boolean canModifyTrip = false;

        // 2. Trạng thái Pending Action
        boolean hasPendingAction =
                pendingAction != null
                        && (
                        pendingAction.getStatus()
                                == AiActionStatus.COLLECTING_INFORMATION

                                || pendingAction.getStatus()
                                == AiActionStatus.WAITING_CONFIRMATION
                );

        // 3. Business Context
        if (tripId != null) {

            Trip trip = tripRepository.findById(tripId)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Trip not found"
                            )
                    );

            // Áp dụng quyền owner cho phiên bản hiện tại
            if (!Objects.equals(trip.getOwnerId(), userId)) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Access denied"
                );
            }

            canModifyTrip = true;

            // Ưu tiên Destination thực tế của Trip
            destination = trip.getDestination();

            // Kiểm tra lịch trình
            hasItinerary =
                    itineraryRepository.existsByTripId_Id(tripId);

            // Kiểm tra dự toán
            Finance finance =
                    financeRepository
                            .findTopByTripIdOrderByFinanceIdDesc(tripId);

            hasFinanceEstimate =
                    finance != null
                            && finance.getPlanTotal() != null;
        }

        // 4. Build Quick Action Context
        return QuickActionContext.builder()

                .conversationId(conversation.getConversationId())

                .tripId(tripId)

                .destination(destination)

                .currentIntent(
                        conversation.getLastIntent() != null
                                ? conversation.getLastIntent().name()
                                : null
                )

                .hasPendingAction(hasPendingAction)

                .hasItinerary(hasItinerary)

                .hasFinanceEstimate(hasFinanceEstimate)

                .canModifyTrip(canModifyTrip)

                .build();
    }

}
