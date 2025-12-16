package com.mimhus.order_module.application.port.in;

import com.mimhus.order_module.application.dto.command.RejectApplicationCommand;

public interface RejectApplicationUseCase {
    void rejectApplication(RejectApplicationCommand command);
}
    