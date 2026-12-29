package nexttrip.app.service.AI.action.handler;

import nexttrip.app.common.enums.AI.AiActionType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AiActionHandlerRegistry {

    private final Map<AiActionType, AiActionHandler> handlers;

    public AiActionHandlerRegistry(
            List<AiActionHandler> handlerList
    ) {
        this.handlers = handlerList.stream()
                .collect(Collectors.toMap(
                        AiActionHandler::getType,
                        Function.identity()
                ));
    }

    public AiActionHandler getHandler(AiActionType type) {

        AiActionHandler handler = handlers.get(type);

        if (handler == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported action type: " + type
            );
        }

        return handler;
    }

}
