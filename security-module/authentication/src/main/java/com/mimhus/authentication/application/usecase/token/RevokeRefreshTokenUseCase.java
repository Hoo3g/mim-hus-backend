package com.mimhus.authentication.application.usecase.token;

import com.mimhus.authentication.domain.model.id.RefreshTokenId;
import com.mimhus.authentication.domain.service.RefreshTokenService;

public class RevokeRefreshTokenUseCase {

    private final RefreshTokenService refreshTokenService;

    public RevokeRefreshTokenUseCase(RefreshTokenService refreshTokenService) {
        this.refreshTokenService = refreshTokenService;
    }

    public void execute(String tokenValue) {
        refreshTokenService.revokeToken(RefreshTokenId.of(tokenValue));
    }
}