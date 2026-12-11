package nexttrip.app.service;

import nexttrip.app.domain.payload.request.LoginRequest;
import nexttrip.app.domain.payload.request.RefreshTokenRequest;
import nexttrip.app.domain.payload.request.UpdateUserPasswordRequest;
import nexttrip.app.domain.payload.response.TokenResponse;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {

    TokenResponse login(LoginRequest request);

    void logout();

    TokenResponse refreshToken(RefreshTokenRequest request);

    Boolean changeUserPassword(UpdateUserPasswordRequest request);
}
