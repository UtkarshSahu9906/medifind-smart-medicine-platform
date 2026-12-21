
package com.medifind.delivery;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeliveryAgentService {

    private final DeliveryAgentRepository deliveryAgentRepository;

    public DeliveryAgentService(
            DeliveryAgentRepository deliveryAgentRepository
    ) {
        this.deliveryAgentRepository = deliveryAgentRepository;
    }

    @Transactional
    public DeliveryAgentResponse createAgent(
            DeliveryAgentRequest request
    ) {
        DeliveryAgent agent = new DeliveryAgent();

        agent.setFullName(request.getFullName());
        agent.setPhone(request.getPhone());
        agent.setLatitude(request.getLatitude());
        agent.setLongitude(request.getLongitude());
        agent.setMaxCapacity(request.getMaxCapacity());
        agent.setCurrentLoad(0);
        agent.setStatus(DeliveryStatus.AVAILABLE);

        DeliveryAgent savedAgent =
                deliveryAgentRepository.save(agent);

        return mapToResponse(savedAgent);
    }

    @Transactional(readOnly = true)
    public List<DeliveryAgentResponse> getAllAgents() {

        return deliveryAgentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DeliveryAgentResponse> getAvailableAgents() {

        return deliveryAgentRepository
                .findAvailableAgentsWithCapacity(
                        DeliveryStatus.AVAILABLE
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private DeliveryAgentResponse mapToResponse(
            DeliveryAgent agent
    ) {
        return new DeliveryAgentResponse(
                agent.getId(),
                agent.getFullName(),
                agent.getPhone(),
                agent.getLatitude(),
                agent.getLongitude(),
                agent.getMaxCapacity(),
                agent.getCurrentLoad(),
                agent.getStatus(),
                agent.getUpdatedAt()
        );
    }
}
