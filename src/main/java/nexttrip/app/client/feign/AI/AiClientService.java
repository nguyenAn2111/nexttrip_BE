package nexttrip.app.client.feign.AI;

import feign.FeignException;

import lombok.extern.slf4j.Slf4j;
import nexttrip.app.client.feign.AI.request.AiSuggestionsRequest;
import nexttrip.app.client.feign.AI.response.AiSuggestionsResponse;
import nexttrip.fw.web.rest.vm.BaseResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.SocketTimeoutException;

@Service
@Slf4j

public class AiClientService {

    private final AiClient aiClient;
    private final String internalToken;


    public AiClientService(
            AiClient aiClient,
            @Value("${partner.ai.internal-token}") String internalToken
    ) {
        this.aiClient = aiClient;
        this.internalToken = internalToken;
    }

    public BaseResponse<AiSuggestionsResponse> suggest(AiSuggestionsRequest request) {
        try{
        AiSuggestionsResponse data = aiClient.suggest(internalToken, request);

        BaseResponse<AiSuggestionsResponse> response = new BaseResponse<>();
        response.setData(data);
        return response;}
        catch (FeignException exception){
            if(exception.status() == 504 || hasSocketTimeout(exception)){
                log.warn("AI: API suggestions timeout");
                throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "AI service: suggest timeout",exception);
            }
        throw exception;
        }
    }

    private boolean hasSocketTimeout(Throwable error){
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SocketTimeoutException){return true;}
        }
        return false;
    }
}
