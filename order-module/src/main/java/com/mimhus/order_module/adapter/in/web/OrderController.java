package com.mimhus.order_module.adapter.in.web;

import com.mimhus.order_module.adapter.in.web.dto.ApplyToOrderRequest;
import com.mimhus.order_module.adapter.in.web.dto.CreateOrderRequest;
import com.mimhus.order_module.adapter.in.web.dto.RejectApplicationRequest;
import com.mimhus.order_module.application.dto.command.ApplyToOrderCommand;
import com.mimhus.order_module.application.dto.command.ApproveApplicationCommand;
import com.mimhus.order_module.application.dto.command.CreateOrderCommand;
import com.mimhus.order_module.application.dto.command.RejectApplicationCommand;
import com.mimhus.order_module.application.dto.reponse.ApplicationResponse;
import com.mimhus.order_module.application.dto.reponse.OrderDetailsResponse;
import com.mimhus.order_module.application.dto.reponse.OrderResponse;
import com.mimhus.order_module.application.port.in.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    
    private final CreateOrderUseCase createOrderUseCase;
    private final ApplyToOrderUseCase applyToOrderUseCase;
    private final ApproveApplicationUseCase approveApplicationUseCase;
    private final RejectApplicationUseCase rejectApplicationUseCase;
    private final GetOrderDetailsUseCase getOrderDetailsUseCase;
    
    public OrderController(CreateOrderUseCase createOrderUseCase,
                          ApplyToOrderUseCase applyToOrderUseCase,
                          ApproveApplicationUseCase approveApplicationUseCase,
                          RejectApplicationUseCase rejectApplicationUseCase,
                          GetOrderDetailsUseCase getOrderDetailsUseCase) {
        this.createOrderUseCase = createOrderUseCase;
        this.applyToOrderUseCase = applyToOrderUseCase;
        this.approveApplicationUseCase = approveApplicationUseCase;
        this.rejectApplicationUseCase = rejectApplicationUseCase;
        this.getOrderDetailsUseCase = getOrderDetailsUseCase;
    }
    
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader("X-User-Id") String userId) {
        
        var command = new CreateOrderCommand(
            userId,
            request.getPosterType(),
            request.getPosterName(),
            request.getOrderType(),
            request.getTitle(),
            request.getDescription(),
            request.getSubjects(),
            request.getGradeLevel(),
            request.getLocation(),
            request.getSchedule(),
            request.getHourlyRate(),
            request.getContactInfo()
        );
        
        var response = createOrderUseCase.createOrder(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailsResponse> getOrderDetails(
            @PathVariable("orderId") String orderId) {
        
        var response = getOrderDetailsUseCase.getOrderDetails(orderId);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{orderId}/applications")
    public ResponseEntity<ApplicationResponse> applyToOrder(
            @PathVariable("orderId") String orderId,
            @Valid @RequestBody ApplyToOrderRequest request,
            @RequestHeader("X-User-Id") String userId) {
        
        var command = new ApplyToOrderCommand(
            orderId,
            userId,
            request.getApplicantType(),
            request.getApplicantName(),
            request.getMessage()
        );
        
        var response = applyToOrderUseCase.applyToOrder(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/{orderId}/applications/{applicationId}/approve")
    public ResponseEntity<Void> approveApplication(
            @PathVariable("orderId") String orderId,
            @PathVariable("applicationId") String applicationId,
            @RequestHeader("X-User-Id") String userId) {
        
        var command = new ApproveApplicationCommand(
            orderId,
            applicationId,
            userId
        );
        
        approveApplicationUseCase.approveApplication(command);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/{orderId}/applications/{applicationId}/reject")
    public ResponseEntity<Void> rejectApplication(
            @PathVariable("orderId") String orderId,
            @PathVariable("applicationId") String applicationId,
            @Valid @RequestBody RejectApplicationRequest request,
            @RequestHeader("X-User-Id") String userId) {
        
        var command = new RejectApplicationCommand(
            orderId,
            applicationId,
            userId,
            request.getReason()
        );
        
        rejectApplicationUseCase.rejectApplication(command);
        return ResponseEntity.ok().build();
    }
}
