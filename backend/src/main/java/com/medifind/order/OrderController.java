package com.medifind.order;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @Valid @RequestBody OrderCreateRequest request
    ) {
        return orderService.createOrder(request);
    }
    @GetMapping("/my")
    public java.util.List<OrderResponse> getMyOrders() {
        return orderService.getMyOrders();
    }
}