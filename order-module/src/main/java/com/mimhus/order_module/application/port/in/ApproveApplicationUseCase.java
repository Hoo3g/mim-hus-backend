package com.mimhus.order_module.application.port.in;

import com.mimhus.order_module.application.dto.command.ApproveApplicationCommand;

public interface ApproveApplicationUseCase {
    void approveApplication(ApproveApplicationCommand command);
}
    