
package com.medifind.delivery;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/delivery-agents")
public class DeliveryAgentController {

    private final DeliveryAgentService deliveryAgentService;

    public DeliveryAgentController(
            DeliveryAgentService deliveryAgentService
    ) {
        this.deliveryAgentService = deliveryAgentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryAgentResponse createAgent(
            @Valid @RequestBody DeliveryAgentRequest request
    ) {
        return deliveryAgentService.createAgent(request);
    }

    @GetMapping
    public List<DeliveryAgentResponse> getAllAgents() {
        return deliveryAgentService.getAllAgents();
    }

    @GetMapping("/available")
    public List<DeliveryAgentResponse> getAvailableAgents() {
        return deliveryAgentService.getAvailableAgents();
    }
}
