package com.mimhus.authentication.application.usecase;

import com.mimhus.authentication.domain.service.RefreshTokenService;
import com.mimhus.shared_kernel.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LogoutUseCase {
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public void execute(UserId userId) {
        refreshTokenService.revokeAllUserTokens(userId);
    }
}